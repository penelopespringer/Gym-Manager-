package at.htl.model.membership;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RenewRequest(@NotNull @Min(1) @Max(24) Integer months) {
}
