package at.htl.workloads.course;

import at.htl.model.booking.BookingStatus;
import at.htl.model.course.CourseSession;
import at.htl.model.course.Room;
import at.htl.model.course.SessionSpotsDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class SessionRepository {
    @PersistenceContext
    EntityManager em;

    public CourseSession findById(Long id) {
        return em.find(CourseSession.class, id);
    }

    public List<CourseSession> findByCourse(Long courseId) {
        return em.createQuery("select s from CourseSession s join fetch s.room where s.course.id = :id order by s.startTime",
                        CourseSession.class)
                .setParameter("id", courseId)
                .getResultList();
    }

    // Abfrage 1: freie Plaetze pro Session.
    // LEFT JOIN, sonst wuerden Sessions ohne Buchung fehlen. Die Bedingung auf den Status muss im ON stehen
    // (im WHERE wuerde der left join wieder zu einem inner join werden)
    // count(b.bookedAt) statt count(b): Booking hat einen Composite Key, bei count(b) kann auch die
    // "leere" Zeile vom left join mitgezaehlt werden. count auf eine normale Spalte zaehlt nur echte Buchungen
    public List<SessionSpotsDTO> findSpots(LocalDateTime from, Long courseId) {
        String jpql = """
                select new at.htl.model.course.SessionSpotsDTO(
                    s.id, c.id, c.title, t.firstName, t.lastName, r.name, s.startTime, c.maxParticipants, count(b.bookedAt))
                from CourseSession s
                join s.course c
                join c.trainer t
                join s.room r
                left join s.bookings b on b.status = :booked
                where s.cancelled = false and s.startTime >= :from
                """;
        if (courseId != null) {
            jpql += " and c.id = :courseId";
        }
        jpql += """
                 group by s.id, c.id, c.title, t.firstName, t.lastName, r.name, s.startTime, c.maxParticipants
                 order by s.startTime
                """;
        var query = em.createQuery(jpql, SessionSpotsDTO.class)
                .setParameter("booked", BookingStatus.BOOKED)
                .setParameter("from", from);
        if (courseId != null) {
            query.setParameter("courseId", courseId);
        }
        return query.getResultList();
    }

    // Abfrage 7: gibt es im Raum schon eine Session die sich zeitlich ueberschneidet?
    public boolean roomIsBusy(Room room, LocalDateTime start, LocalDateTime end) {
        Long count = em.createQuery("""
                        select count(s) from CourseSession s
                        where s.room = :room and s.cancelled = false
                          and s.startTime < :end and s.endTime > :start
                        """, Long.class)
                .setParameter("room", room)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
        return count > 0;
    }
}
