package at.htl.model.course;

public record CourseDTO(
        Long id,
        String title,
        String description,
        CourseLevel level,
        Integer maxParticipants,
        Long trainerId,
        String trainerName,
        String category
) {
}
