package at.htl.workloads.booking;

import at.htl.error.DuplicateException;
import at.htl.error.InvalidRequestException;
import at.htl.error.NotFoundException;
import at.htl.model.booking.Booking;
import at.htl.model.booking.BookingDTO;
import at.htl.model.booking.BookingId;
import at.htl.model.booking.BookingStatus;
import at.htl.model.booking.CreateBookingRequest;
import at.htl.model.course.CourseSession;
import at.htl.model.member.Member;
import at.htl.model.membership.BasicMembership;
import at.htl.model.membership.Membership;
import at.htl.workloads.course.SessionRepository;
import at.htl.workloads.member.MemberRepository;
import at.htl.workloads.membership.MembershipRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class BookingServiceImpl implements BookingService {
    @Inject
    BookingRepository bookingRepo;
    @Inject
    MemberRepository memberRepo;
    @Inject
    SessionRepository sessionRepo;
    @Inject
    MembershipRepository membershipRepo;

    @Override
    @Transactional
    public BookingDTO book(CreateBookingRequest r) {
        Member member = memberRepo.findById(r.memberId());
        if (member == null) throw new NotFoundException("Member not found");
        CourseSession session = sessionRepo.findById(r.sessionId());
        if (session == null) throw new NotFoundException("Session not found");

        if (session.isCancelled()) {
            throw new InvalidRequestException("Session is cancelled");
        }
        if (session.getStartTime().isBefore(LocalDateTime.now())) {
            throw new InvalidRequestException("Session is already over");
        }
        if (bookingRepo.findById(new BookingId(member.getId(), session.getId())) != null) {
            throw new DuplicateException("Member already booked this session");
        }

        // Regel 1: nur mit aktiver Mitgliedschaft
        Membership membership = membershipRepo.findActive(member, LocalDate.now());
        if (membership == null) {
            throw new InvalidRequestException("No active membership");
        }

        // Regel 2: Basic hat ein Limit pro Monat
        if (membership instanceof BasicMembership basic) {
            LocalDateTime monthStart = session.getStartTime().toLocalDate().withDayOfMonth(1).atStartOfDay();
            long count = bookingRepo.countForMemberBetween(member, monthStart, monthStart.plusMonths(1));
            if (count >= basic.getMaxBookingsPerMonth()) {
                throw new InvalidRequestException("Booking limit for basic membership reached");
            }
        }

        // Regel 3: wenn voll -> Warteliste
        long booked = bookingRepo.countBooked(session);
        BookingStatus status = booked >= session.getCourse().getMaxParticipants()
                ? BookingStatus.WAITLIST
                : BookingStatus.BOOKED;

        Booking booking = new Booking(member, session, status);
        bookingRepo.add(booking);
        return BookingMapper.toDto(booking);
    }

    // Stornieren + Nachruecken passiert in EINER Transaktion,
    // sonst koennte ein Platz verloren gehen wenn dazwischen was schief geht
    @Override
    @Transactional
    public BookingDTO cancel(Long memberId, Long sessionId) {
        Booking booking = findBooking(memberId, sessionId);
        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.ATTENDED) {
            throw new InvalidRequestException("Booking can not be cancelled");
        }
        boolean hadSpot = booking.getStatus() == BookingStatus.BOOKED;
        booking.setStatus(BookingStatus.CANCELLED);

        if (hadSpot) {
            Booking next = bookingRepo.findFirstOnWaitlist(booking.getSession());
            if (next != null) {
                next.setStatus(BookingStatus.BOOKED);
            }
        }
        return BookingMapper.toDto(booking);
    }

    @Override
    @Transactional
    public BookingDTO markAttended(Long memberId, Long sessionId) {
        Booking booking = findBooking(memberId, sessionId);
        if (booking.getStatus() != BookingStatus.BOOKED) {
            throw new InvalidRequestException("Only booked bookings can be attended");
        }
        booking.setStatus(BookingStatus.ATTENDED);
        return BookingMapper.toDto(booking);
    }

    @Override
    public List<BookingDTO> getForMember(Long memberId) {
        return bookingRepo.findByMember(memberId).stream().map(BookingMapper::toDto).toList();
    }

    @Override
    public List<BookingDTO> getForSession(Long sessionId) {
        return bookingRepo.findBySession(sessionId).stream().map(BookingMapper::toDto).toList();
    }

    private Booking findBooking(Long memberId, Long sessionId) {
        Booking booking = bookingRepo.findById(new BookingId(memberId, sessionId));
        if (booking == null) throw new NotFoundException("Booking not found");
        return booking;
    }
}
