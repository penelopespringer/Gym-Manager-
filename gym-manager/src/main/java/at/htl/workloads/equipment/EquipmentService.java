package at.htl.workloads.equipment;

import at.htl.model.equipment.CreateDefectRequest;
import at.htl.model.equipment.CreateEquipmentRequest;
import at.htl.model.equipment.DefectReportDTO;
import at.htl.model.equipment.EquipmentDTO;

import java.util.List;

public interface EquipmentService {
    List<EquipmentDTO> getAll();

    EquipmentDTO create(CreateEquipmentRequest request);

    void delete(Long id);

    DefectReportDTO reportDefect(Long equipmentId, CreateDefectRequest request);

    DefectReportDTO resolveDefect(Long defectId);

    List<DefectReportDTO> getOpenDefects();
}
