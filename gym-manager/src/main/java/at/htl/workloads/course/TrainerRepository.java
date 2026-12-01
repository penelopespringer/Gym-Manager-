package at.htl.workloads.course;

import at.htl.model.booking.BookingStatus;
import at.htl.model.course.Trainer;
import at.htl.model.course.TrainerUtilizationDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@ApplicationScoped
public class TrainerRepository {
    @PersistenceContext
    EntityManager em;

    public Trainer findById(Long id) {
        return em.find(Trainer.class, id);
    }

    public List<Trainer> findAll() {
        return em.createQuery("select t from Trainer t order by t.lastName", Trainer.class).getResultList();
    }

    // Abfrage 3: LEFT JOIN damit auch Trainer ohne Sessions mit 0 angezeigt werden
    public List<TrainerUtilizationDTO> utilization() {
        return em.createQuery("""
                        select new at.htl.model.course.TrainerUtilizationDTO(
                            t.id, t.firstName, t.lastName, count(distinct s.id), count(b.bookedAt))
                        from Trainer t
                        left join t.courses c
                        left join c.sessions s on s.cancelled = false
                        left join s.bookings b on b.status in :status
                        group by t.id, t.firstName, t.lastName
                        order by count(b.bookedAt) desc
                        """, TrainerUtilizationDTO.class)
                .setParameter("status", List.of(BookingStatus.BOOKED, BookingStatus.ATTENDED))
                .getResultList();
    }
}
