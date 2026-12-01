package at.htl.workloads.equipment;

import at.htl.model.equipment.DefectReport;
import at.htl.model.equipment.Equipment;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@ApplicationScoped
public class EquipmentRepository {
    @PersistenceContext
    EntityManager em;

    public Equipment findById(Long id) {
        return em.find(Equipment.class, id);
    }

    public List<Equipment> findAll() {
        return em.createQuery("select e from Equipment e left join fetch e.room order by e.name", Equipment.class)
                .getResultList();
    }

    public DefectReport findDefect(Long id) {
        return em.find(DefectReport.class, id);
    }

    public List<DefectReport> findOpenDefects() {
        return em.createQuery("select d from DefectReport d join fetch d.equipment where d.resolved = false order by d.reportedAt",
                DefectReport.class).getResultList();
    }

    public long countOpenDefects(Equipment equipment) {
        return em.createQuery("select count(d) from DefectReport d where d.equipment = :e and d.resolved = false", Long.class)
                .setParameter("e", equipment)
                .getSingleResult();
    }

    public void add(Equipment equipment) {
        em.persist(equipment);
    }

    public void addDefect(DefectReport defect) {
        em.persist(defect);
    }

    public void delete(Equipment equipment) {
        em.remove(equipment);
    }
}
