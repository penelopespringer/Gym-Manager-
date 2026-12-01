package at.htl.model.membership;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// type = BASIC, PREMIUM oder STUDENT. Die restlichen Felder je nach Typ
public record CreateMembershipRequest(
        @NotNull Long memberId,
        @NotBlank String type,
        @NotNull @Min(1) Integer months,
        Integer maxBookingsPerMonth,
        Boolean saunaAccess,
        Integer guestPasses,
        String schoolName
) {
}
