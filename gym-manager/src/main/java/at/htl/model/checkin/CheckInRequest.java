package at.htl.model.checkin;

import jakarta.validation.constraints.NotNull;

public record CheckInRequest(@NotNull Long memberId) {
}
