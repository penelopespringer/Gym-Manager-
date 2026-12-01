package at.htl.workloads.membership;

import at.htl.model.member.Member;
import at.htl.model.membership.Membership;
import at.htl.model.membership.MonthlyRevenueDTO;
import at.htl.model.membership.Payment;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class MembershipRepository {
    @PersistenceContext
    EntityManager em;

    public Membership findById(Long id) {
        return em.find(Membership.class, id);
    }

    public List<Membership> findByMember(Long memberId) {
        return em.createQuery("select m from Membership m where m.member.id = :id order by m.startDate desc", Membership.class)
                .setParameter("id", memberId)
                .getResultList();
    }

    // die Mitgliedschaft die am Tag "day" gueltig ist (oder null)
    public Membership findActive(Member member, LocalDate day) {
        return em.createQuery("""
                        select m from Membership m
                        where m.member = :member and m.startDate <= :day and m.endDate >= :day
                        order by m.endDate desc
                        """, Membership.class)
                .setParameter("member", member)
                .setParameter("day", day)
                .setMaxResults(1)
                .getResultStream().findFirst().orElse(null);
    }

    // Abfrage 5: polymorphe Query, mit TYPE() kann man auf eine Unterklasse filtern
    public List<Membership> findExpiring(LocalDate from, LocalDate to, String type) {
        String jpql = "select m from Membership m join fetch m.member where m.endDate between :from and :to";
        if ("BASIC".equals(type)) {
            jpql += " and type(m) = BasicMembership";
        } else if ("PREMIUM".equals(type)) {
            jpql += " and type(m) = PremiumMembership";
        } else if ("STUDENT".equals(type)) {
            jpql += " and type(m) = StudentMembership";
        }
        jpql += " order by m.endDate";
        return em.createQuery(jpql, Membership.class)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();
    }

    public void add(Membership membership) {
        em.persist(membership);
    }

    public void addPayment(Payment payment) {
        em.persist(payment);
    }

    public List<Payment> findPayments(Long membershipId) {
        return em.createQuery("select p from Payment p where p.membership.id = :id order by p.paidAt", Payment.class)
                .setParameter("id", membershipId)
                .getResultList();
    }

    // Abfrage 6: Native Query, weil es date_trunc in JPQL nicht gibt
    @SuppressWarnings("unchecked")
    public List<MonthlyRevenueDTO> revenuePerMonth() {
        List<Object[]> rows = em.createNativeQuery("""
                select to_char(date_trunc('month', p.paid_at), 'YYYY-MM') as month,
                       sum(p.amount) as total,
                       count(*) as cnt
                from gym.payment p
                group by date_trunc('month', p.paid_at)
                order by 1
                """).getResultList();
        return rows.stream()
                .map(r -> new MonthlyRevenueDTO((String) r[0], (BigDecimal) r[1], ((Number) r[2]).longValue()))
                .toList();
    }
}
