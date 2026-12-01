package at.htl.model.membership;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MembershipDTO(
        Long id,
        String type,
        Long memberId,
        String memberName,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal monthlyFee,
        boolean active
) {
}
