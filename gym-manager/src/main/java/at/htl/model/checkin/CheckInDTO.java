package at.htl.model.checkin;

import java.time.LocalDateTime;

public record CheckInDTO(Long id, Long memberId, String memberName, LocalDateTime checkInTime, LocalDateTime checkOutTime) {
}
