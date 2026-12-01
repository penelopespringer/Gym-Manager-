package at.htl.workloads.course;

import at.htl.model.course.CourseCategory;
import at.htl.model.course.Room;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

// TODO: Kategorien eigentlich in eigenes Repository
@ApplicationScoped
public class RoomRepository {
    @PersistenceContext
    EntityManager em;

    public Room findById(Long id) {
        return em.find(Room.class, id);
    }

    public List<Room> findAll() {
        return em.createQuery("select r from Room r order by r.name", Room.class).getResultList();
    }

    public CourseCategory findCategory(Long id) {
        return em.find(CourseCategory.class, id);
    }

    public List<CourseCategory> findAllCategories() {
        return em.createQuery("select c from CourseCategory c order by c.name", CourseCategory.class).getResultList();
    }
}
