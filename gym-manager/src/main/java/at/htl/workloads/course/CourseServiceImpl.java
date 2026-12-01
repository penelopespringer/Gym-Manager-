package at.htl.workloads.course;

import at.htl.error.InvalidRequestException;
import at.htl.error.NotFoundException;
import at.htl.model.booking.Booking;
import at.htl.model.booking.BookingStatus;
import at.htl.model.course.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class CourseServiceImpl implements CourseService {
    @Inject
    CourseRepository courseRepo;
    @Inject
    SessionRepository sessionRepo;
    @Inject
    TrainerRepository trainerRepo;
    @Inject
    RoomRepository roomRepo;

    @Override
    public List<CourseDTO> search(String title, CourseLevel level, Long categoryId, Long trainerId) {
        return courseRepo.search(title, level, categoryId, trainerId).stream().map(CourseMapper::toDto).toList();
    }

    @Override
    public CourseDTO getById(Long id) {
        return CourseMapper.toDto(findCourse(id));
    }

    @Override
    @Transactional
    public CourseDTO create(CreateCourseRequest r) {
        Trainer trainer = trainerRepo.findById(r.trainerId());
        if (trainer == null) throw new NotFoundException("Trainer not found");
        CourseCategory category = roomRepo.findCategory(r.categoryId());
        if (category == null) throw new NotFoundException("Category not found");

        FitnessCourse c = new FitnessCourse(r.title(), r.description(), r.level(), r.maxParticipants(), trainer, category);
        courseRepo.add(c);
        return CourseMapper.toDto(c);
    }

    // loescht auch alle Sessions und deren Buchungen (cascade)
    @Override
    @Transactional
    public void delete(Long id) {
        courseRepo.delete(findCourse(id));
    }

    @Override
    public List<SessionDTO> getSessions(Long courseId) {
        findCourse(courseId);
        return sessionRepo.findByCourse(courseId).stream().map(CourseMapper::toDto).toList();
    }

    @Override
    @Transactional
    public SessionDTO addSession(Long courseId, CreateSessionRequest r) {
        FitnessCourse course = findCourse(courseId);
        Room room = roomRepo.findById(r.roomId());
        if (room == null) throw new NotFoundException("Room not found");
        if (!r.endTime().isAfter(r.startTime())) {
            throw new InvalidRequestException("endTime must be after startTime");
        }
        if (room.getCapacity() < course.getMaxParticipants()) {
            throw new InvalidRequestException("Room is too small for this course");
        }
        if (sessionRepo.roomIsBusy(room, r.startTime(), r.endTime())) {
            throw new InvalidRequestException("Room is already used at this time");
        }
        CourseSession session = new CourseSession(room, r.startTime(), r.endTime());
        // Master/Detail: Session wird ueber den Kurs hinzugefuegt, cascade speichert sie mit
        course.addSession(session);
        return CourseMapper.toDto(session);
    }

    @Override
    @Transactional
    public SessionDTO cancelSession(Long sessionId) {
        CourseSession s = sessionRepo.findById(sessionId);
        if (s == null) throw new NotFoundException("Session not found");
        s.setCancelled(true);
        // alle Buchungen auch stornieren
        for (Booking b : s.getBookings()) {
            b.setStatus(BookingStatus.CANCELLED);
        }
        return CourseMapper.toDto(s);
    }

    @Override
    public List<SessionSpotsDTO> getSpots(Long courseId) {
        return sessionRepo.findSpots(LocalDateTime.now(), courseId);
    }

    @Override
    public List<TrainerDTO> getTrainers() {
        return trainerRepo.findAll().stream().map(CourseMapper::toDto).toList();
    }

    @Override
    public List<TrainerUtilizationDTO> getTrainerUtilization() {
        return trainerRepo.utilization();
    }

    @Override
    public List<RoomDTO> getRooms() {
        return roomRepo.findAll().stream().map(CourseMapper::toDto).toList();
    }

    @Override
    public List<CategoryDTO> getCategories() {
        return roomRepo.findAllCategories().stream().map(CourseMapper::toDto).toList();
    }

    private FitnessCourse findCourse(Long id) {
        FitnessCourse c = courseRepo.findById(id);
        if (c == null) throw new NotFoundException("Course not found");
        return c;
    }
}
