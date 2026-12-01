package at.htl.model.course;

import java.math.BigDecimal;

public record TrainerDTO(Long id, String firstName, String lastName, String specialization, BigDecimal hourlyRate) {
}
