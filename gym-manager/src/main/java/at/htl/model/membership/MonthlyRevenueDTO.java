package at.htl.model.membership;

import java.math.BigDecimal;

public record MonthlyRevenueDTO(String month, BigDecimal total, Long paymentCount) {
}
