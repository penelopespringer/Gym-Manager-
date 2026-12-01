package at.htl.model.booking;

import java.time.LocalDateTime;

public record BookingDTO(
        Long memberId,
        String memberName,
        Long sessionId,
        String courseTitle,
        LocalDateTime sessionStart,
        LocalDateTime bookedAt,
        BookingStatus status
) {
}
