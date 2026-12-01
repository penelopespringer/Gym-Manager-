package at.htl.model.course;

public record TrainerUtilizationDTO(
        Long trainerId,
        String firstName,
        String lastName,
        Long sessionCount,
        Long participantCount
) {
}
