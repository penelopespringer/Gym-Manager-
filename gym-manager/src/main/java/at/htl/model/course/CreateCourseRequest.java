package at.htl.model.course;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCourseRequest(
        @NotBlank String title,
        String description,
        @NotNull CourseLevel level,
        @NotNull @Min(1) Integer maxParticipants,
        @NotNull Long trainerId,
        @NotNull Long categoryId
) {
}
