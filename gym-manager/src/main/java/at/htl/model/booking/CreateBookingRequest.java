package at.htl.model.booking;

import jakarta.validation.constraints.NotNull;

public record CreateBookingRequest(@NotNull Long memberId, @NotNull Long sessionId) {
}
