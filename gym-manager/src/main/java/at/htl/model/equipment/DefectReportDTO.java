package at.htl.model.equipment;

import java.time.LocalDateTime;

public record DefectReportDTO(Long id, Long equipmentId, String equipmentName, String description,
                              LocalDateTime reportedAt, boolean resolved) {
}
