package at.htl.workloads.course;

import at.htl.model.course.*;

public class CourseMapper {
    public static CourseDTO toDto(FitnessCourse c) {
        return new CourseDTO(c.getId(), c.getTitle(), c.getDescription(), c.getLevel(), c.getMaxParticipants(),
                c.getTrainer().getId(), c.getTrainer().getFirstName() + " " + c.getTrainer().getLastName(),
                c.getCategory().getName());
    }

    public static SessionDTO toDto(CourseSession s) {
        return new SessionDTO(s.getId(), s.getCourse().getId(), s.getCourse().getTitle(), s.getRoom().getName(),
                s.getStartTime(), s.getEndTime(), s.isCancelled());
    }

    public static TrainerDTO toDto(Trainer t) {
        return new TrainerDTO(t.getId(), t.getFirstName(), t.getLastName(), t.getSpecialization(), t.getHourlyRate());
    }

    public static RoomDTO toDto(Room r) {
        return new RoomDTO(r.getId(), r.getName(), r.getCapacity());
    }

    public static CategoryDTO toDto(CourseCategory c) {
        return new CategoryDTO(c.getId(), c.getName());
    }
}
