package at.htl.model.course;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateSessionRequest(
        @NotNull Long roomId,
        @NotNull LocalDateTime startTime,
        @NotNull LocalDateTime endTime
) {
}
