package at.htl.model.course;

import java.time.LocalDateTime;

public record SessionDTO(
        Long id,
        Long courseId,
        String courseTitle,
        String roomName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        boolean cancelled
) {
}
