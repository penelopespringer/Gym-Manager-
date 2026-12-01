package at.htl.workloads.course;

import at.htl.model.course.*;

import java.util.List;

public interface CourseService {
    List<CourseDTO> search(String title, CourseLevel level, Long categoryId, Long trainerId);

    CourseDTO getById(Long id);

    CourseDTO create(CreateCourseRequest request);

    void delete(Long id);

    List<SessionDTO> getSessions(Long courseId);

    SessionDTO addSession(Long courseId, CreateSessionRequest request);

    SessionDTO cancelSession(Long sessionId);

    List<SessionSpotsDTO> getSpots(Long courseId);

    List<TrainerDTO> getTrainers();

    List<TrainerUtilizationDTO> getTrainerUtilization();

    List<RoomDTO> getRooms();

    List<CategoryDTO> getCategories();
}
