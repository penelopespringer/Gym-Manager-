package at.htl.workloads.course;

import at.htl.model.course.CourseLevel;
import at.htl.model.course.FitnessCourse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Fetch;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class CourseRepository {
    @PersistenceContext
    EntityManager em;

    public FitnessCourse findById(Long id) {
        return em.find(FitnessCourse.class, id);
    }

    // Abfrage 4: Criteria API, weil alle Filter optional sind.
    // Mit JPQL muesste man den String zusammenbauen (siehe MembershipRepository.findExpiring)
    public List<FitnessCourse> search(String title, CourseLevel level, Long categoryId, Long trainerId) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<FitnessCourse> cq = cb.createQuery(FitnessCourse.class);
        Root<FitnessCourse> course = cq.from(FitnessCourse.class);
        // join fetch gegen N+1 Problem
        Fetch<Object, Object> trainerFetch = course.fetch("trainer");
        Fetch<Object, Object> categoryFetch = course.fetch("category");

        List<Predicate> predicates = new ArrayList<>();
        if (title != null && !title.isBlank()) {
            predicates.add(cb.like(cb.lower(course.get("title")), "%" + title.toLowerCase() + "%"));
        }
        if (level != null) {
            predicates.add(cb.equal(course.get("level"), level));
        }
        if (categoryId != null) {
            predicates.add(cb.equal(course.get("category").get("id"), categoryId));
        }
        if (trainerId != null) {
            predicates.add(cb.equal(course.get("trainer").get("id"), trainerId));
        }

        cq.select(course)
                .where(predicates.toArray(new Predicate[0]))
                .orderBy(cb.asc(course.get("title")));
        return em.createQuery(cq).getResultList();
    }

    public void add(FitnessCourse course) {
        em.persist(course);
    }

    public void delete(FitnessCourse course) {
        em.remove(course);
    }
}
