package at.htl.workloads.booking;

import at.htl.model.booking.Booking;
import at.htl.model.booking.BookingId;
import at.htl.model.booking.BookingStatus;
import at.htl.model.course.CourseSession;
import at.htl.model.member.Member;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class BookingRepository {
    @PersistenceContext
    EntityManager em;

    public Booking findById(BookingId id) {
        return em.find(Booking.class, id);
    }

    public List<Booking> findByMember(Long memberId) {
        return em.createQuery("""
                        select b from Booking b
                        join fetch b.session s
                        join fetch s.course
                        where b.member.id = :id
                        order by s.startTime
                        """, Booking.class)
                .setParameter("id", memberId)
                .getResultList();
    }

    public List<Booking> findBySession(Long sessionId) {
        return em.createQuery("select b from Booking b join fetch b.member where b.session.id = :id order by b.bookedAt",
                        Booking.class)
                .setParameter("id", sessionId)
                .getResultList();
    }

    public long countBooked(CourseSession session) {
        return em.createQuery("select count(b.bookedAt) from Booking b where b.session = :s and b.status = :status", Long.class)
                .setParameter("s", session)
                .setParameter("status", BookingStatus.BOOKED)
                .getSingleResult();
    }

    // fuer das Basic-Limit: wie viele Buchungen hat das Mitglied in diesem Zeitraum (Monat)
    public long countForMemberBetween(Member member, LocalDateTime from, LocalDateTime to) {
        return em.createQuery("""
                        select count(b.bookedAt) from Booking b
                        where b.member = :m and b.status in :status
                          and b.session.startTime >= :from and b.session.startTime < :to
                        """, Long.class)
                .setParameter("m", member)
                .setParameter("status", List.of(BookingStatus.BOOKED, BookingStatus.ATTENDED))
                .setParameter("from", from)
                .setParameter("to", to)
                .getSingleResult();
    }

    // erster auf der Warteliste (wer zuerst gebucht hat)
    public Booking findFirstOnWaitlist(CourseSession session) {
        return em.createQuery("select b from Booking b where b.session = :s and b.status = :status order by b.bookedAt",
                        Booking.class)
                .setParameter("s", session)
                .setParameter("status", BookingStatus.WAITLIST)
                .setMaxResults(1)
                .getResultStream().findFirst().orElse(null);
    }

    public void add(Booking booking) {
        em.persist(booking);
    }
}
