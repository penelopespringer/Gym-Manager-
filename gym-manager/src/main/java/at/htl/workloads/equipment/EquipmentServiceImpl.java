package at.htl.workloads.equipment;

import at.htl.error.InvalidRequestException;
import at.htl.error.NotFoundException;
import at.htl.model.course.Room;
import at.htl.model.equipment.*;
import at.htl.workloads.course.RoomRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class EquipmentServiceImpl implements EquipmentService {
    @Inject
    EquipmentRepository equipmentRepo;
    @Inject
    RoomRepository roomRepo;

    @Override
    public List<EquipmentDTO> getAll() {
        // TODO: N+1 weil countOpenDefects fuer jedes Geraet einzeln, ist aber bei so wenig Geraeten egal
        return equipmentRepo.findAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional
    public EquipmentDTO create(CreateEquipmentRequest r) {
        Room room = null;
        if (r.roomId() != null) {
            room = roomRepo.findById(r.roomId());
            if (room == null) throw new NotFoundException("Room not found");
        }
        Equipment e = new Equipment(r.name(), room, r.purchaseDate());
        equipmentRepo.add(e);
        return toDto(e);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Equipment e = equipmentRepo.findById(id);
        if (e == null) throw new NotFoundException("Equipment not found");
        equipmentRepo.delete(e);
    }

    @Override
    @Transactional
    public DefectReportDTO reportDefect(Long equipmentId, CreateDefectRequest r) {
        Equipment e = equipmentRepo.findById(equipmentId);
        if (e == null) throw new NotFoundException("Equipment not found");
        DefectReport d = new DefectReport(e, r.description());
        equipmentRepo.addDefect(d);
        e.setStatus(EquipmentStatus.OUT_OF_ORDER);
        return toDto(d);
    }

    @Override
    @Transactional
    public DefectReportDTO resolveDefect(Long defectId) {
        DefectReport d = equipmentRepo.findDefect(defectId);
        if (d == null) throw new NotFoundException("Defect not found");
        if (d.isResolved()) throw new InvalidRequestException("Defect is already resolved");
        d.setResolved(true);
        // Geraet erst wieder verfuegbar wenn kein offener Schaden mehr da ist.
        // Achtung: count-Query loest vorher einen flush aus, deshalb ist "d" schon als resolved mitgezaehlt
        if (equipmentRepo.countOpenDefects(d.getEquipment()) == 0) {
            d.getEquipment().setStatus(EquipmentStatus.AVAILABLE);
        }
        return toDto(d);
    }

    @Override
    public List<DefectReportDTO> getOpenDefects() {
        return equipmentRepo.findOpenDefects().stream().map(this::toDto).toList();
    }

    private EquipmentDTO toDto(Equipment e) {
        return new EquipmentDTO(e.getId(), e.getName(), e.getRoom() == null ? null : e.getRoom().getName(),
                e.getPurchaseDate(), e.getStatus(), e.getId() == null ? 0 : equipmentRepo.countOpenDefects(e));
    }

    private DefectReportDTO toDto(DefectReport d) {
        return new DefectReportDTO(d.getId(), d.getEquipment().getId(), d.getEquipment().getName(),
                d.getDescription(), d.getReportedAt(), d.isResolved());
    }
}
