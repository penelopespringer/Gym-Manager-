package at.htl.workloads.checkin;

import at.htl.model.checkin.ActiveMemberDTO;
import at.htl.model.checkin.CheckIn;
import at.htl.model.member.Member;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@ApplicationScoped
public class CheckInRepository {
    @PersistenceContext
    EntityManager em;

    public CheckIn findById(Long id) {
        return em.find(CheckIn.class, id);
    }

    public List<CheckIn> findOpen() {
        return em.createNamedQuery(CheckIn.OPEN, CheckIn.class).getResultList();
    }

    public boolean hasOpenCheckIn(Member member) {
        Long count = em.createQuery("select count(c) from CheckIn c where c.member = :m and c.checkOutTime is null", Long.class)
                .setParameter("m", member)
                .getSingleResult();
        return count > 0;
    }

    // Abfrage 2: NamedQuery (steht oben in CheckIn) mit GROUP BY + HAVING
    public List<ActiveMemberDTO> mostActive(long min) {
        return em.createNamedQuery(CheckIn.ACTIVE_MEMBERS, ActiveMemberDTO.class)
                .setParameter("min", min)
                .getResultList();
    }

    public void add(CheckIn checkIn) {
        em.persist(checkIn);
    }
}
