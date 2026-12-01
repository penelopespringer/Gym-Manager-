package at.htl.model.course;

import java.time.LocalDateTime;

public record SessionSpotsDTO(
        Long sessionId,
        Long courseId,
        String courseTitle,
        String trainerName,
        String roomName,
        LocalDateTime startTime,
        Integer maxParticipants,
        Long booked,
        Long freeSpots
) {
    // Konstruktor fuer "select new" in der Query, freeSpots wird hier ausgerechnet
    public SessionSpotsDTO(Long sessionId, Long courseId, String courseTitle, String trainerFirst, String trainerLast,
                           String roomName, LocalDateTime startTime, Integer maxParticipants, Long booked) {
        this(sessionId, courseId, courseTitle, trainerFirst + " " + trainerLast, roomName, startTime,
                maxParticipants, booked, Math.max(0, maxParticipants - booked));
    }
}
