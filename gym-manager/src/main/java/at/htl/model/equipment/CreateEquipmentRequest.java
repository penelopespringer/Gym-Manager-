package at.htl.model.equipment;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record CreateEquipmentRequest(@NotBlank String name, Long roomId, LocalDate purchaseDate) {
}
