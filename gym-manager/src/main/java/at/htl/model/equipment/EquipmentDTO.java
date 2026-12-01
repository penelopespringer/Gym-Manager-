package at.htl.model.equipment;

import java.time.LocalDate;

public record EquipmentDTO(Long id, String name, String roomName, LocalDate purchaseDate, EquipmentStatus status, long openDefects) {
}
