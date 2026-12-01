package at.htl.model.equipment;

import jakarta.validation.constraints.NotBlank;

public record CreateDefectRequest(@NotBlank String description) {
}
