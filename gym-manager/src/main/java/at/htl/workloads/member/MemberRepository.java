package at.htl.workloads.member;

import at.htl.model.member.Member;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@ApplicationScoped
public class MemberRepository {
    @PersistenceContext
    EntityManager em;

    public Member findById(Long id) {
        return em.find(Member.class, id);
    }

    public List<Member> findAll() {
        return em.createQuery("select m from Member m order by m.lastName, m.firstName", Member.class).getResultList();
    }

    public Member findByEmail(String email) {
        return em.createQuery("select m from Member m where lower(m.email) = lower(:email)", Member.class)
                .setParameter("email", email)
                .getResultStream().findFirst().orElse(null);
    }

    public void add(Member member) {
        em.persist(member);
    }

    public void delete(Member member) {
        em.remove(member);
    }
}
