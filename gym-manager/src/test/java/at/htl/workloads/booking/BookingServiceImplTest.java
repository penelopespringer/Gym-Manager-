package at.htl.workloads.booking;

import at.htl.error.InvalidRequestException;
import at.htl.model.booking.Booking;
import at.htl.model.booking.BookingDTO;
import at.htl.model.booking.BookingStatus;
import at.htl.model.booking.CreateBookingRequest;
import at.htl.model.course.*;
import at.htl.model.member.Member;
import at.htl.model.membership.BasicMembership;
import at.htl.model.membership.PremiumMembership;
import at.htl.workloads.course.SessionRepository;
import at.htl.workloads.member.MemberRepository;
import at.htl.workloads.membership.MembershipRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Unit-Test ohne Quarkus und ohne Datenbank, die Repositories sind Mocks
class BookingServiceImplTest {

    BookingServiceImpl service;
    Member member;
    CourseSession session;

    @BeforeEach
    void setUp() {
        service = new BookingServiceImpl();
        service.bookingRepo = mock(BookingRepository.class);
        service.memberRepo = mock(MemberRepository.class);
        service.sessionRepo = mock(SessionRepository.class);
        service.membershipRepo = mock(MembershipRepository.class);

        member = new Member("Test", "Member", "test@example.com", null, null);
        Trainer trainer = new Trainer("T", "Rainer", "Yoga", BigDecimal.TEN);
        FitnessCourse course = new FitnessCourse("Yoga", null, CourseLevel.BEGINNER, 2, trainer, new CourseCategory("Yoga"));
        session = new CourseSession(new Room("Raum", 10), LocalDateTime.now().plusDays(3), LocalDateTime.now().plusDays(3).plusHours(1));
        course.addSession(session);

        when(service.memberRepo.findById(1L)).thenReturn(member);
        when(service.sessionRepo.findById(2L)).thenReturn(session);
    }

    @Test
    void bookWithFreeSpotIsBooked() {
        when(service.membershipRepo.findActive(any(), any())).thenReturn(premium());
        when(service.bookingRepo.countBooked(session)).thenReturn(1L);

        BookingDTO dto = service.book(new CreateBookingRequest(1L, 2L));

        assertEquals(BookingStatus.BOOKED, dto.status());
        verify(service.bookingRepo).add(any(Booking.class));
    }

    @Test
    void bookFullSessionGoesToWaitlist() {
        when(service.membershipRepo.findActive(any(), any())).thenReturn(premium());
        when(service.bookingRepo.countBooked(session)).thenReturn(2L); // max ist 2

        BookingDTO dto = service.book(new CreateBookingRequest(1L, 2L));

        assertEquals(BookingStatus.WAITLIST, dto.status());
    }

    @Test
    void bookWithoutMembershipThrows() {
        when(service.membershipRepo.findActive(any(), any())).thenReturn(null);

        assertThrows(InvalidRequestException.class, () -> service.book(new CreateBookingRequest(1L, 2L)));
        verify(service.bookingRepo, never()).add(any());
    }

    @Test
    void basicLimitReachedThrows() {
        BasicMembership basic = new BasicMembership(member, LocalDate.now().minusDays(10), LocalDate.now().plusDays(100),
                new BigDecimal("29.90"), 2);
        when(service.membershipRepo.findActive(any(), any())).thenReturn(basic);
        when(service.bookingRepo.countForMemberBetween(any(), any(), any())).thenReturn(2L);

        assertThrows(InvalidRequestException.class, () -> service.book(new CreateBookingRequest(1L, 2L)));
    }

    @Test
    void cancelMovesFirstWaitlistUp() {
        Booking booking = new Booking(member, session, BookingStatus.BOOKED);
        Member other = new Member("Other", "Member", "other@example.com", null, null);
        Booking waiting = new Booking(other, session, BookingStatus.WAITLIST);
        when(service.bookingRepo.findById(any())).thenReturn(booking);
        when(service.bookingRepo.findFirstOnWaitlist(session)).thenReturn(waiting);

        service.cancel(1L, 2L);

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(BookingStatus.BOOKED, waiting.getStatus());
    }

    @Test
    void cancelWaitlistBookingDoesNotMoveAnyoneUp() {
        Booking booking = new Booking(member, session, BookingStatus.WAITLIST);
        when(service.bookingRepo.findById(any())).thenReturn(booking);

        service.cancel(1L, 2L);

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        verify(service.bookingRepo, never()).findFirstOnWaitlist(any());
    }

    private PremiumMembership premium() {
        return new PremiumMembership(member, LocalDate.now().minusDays(10), LocalDate.now().plusDays(100),
                new BigDecimal("49.90"), true, 2);
    }
}
