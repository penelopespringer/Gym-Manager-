package at.htl.model.membership;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentDTO(Long id, Long membershipId, BigDecimal amount, LocalDateTime paidAt) {
}
