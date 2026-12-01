package at.htl.model.course;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// MASTER: ein Kurs hat viele Termine (CourseSession)
@Entity
public class FitnessCourse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(length = 500)
    private String description;

    // als String speichern, nicht als Zahl (ordinal) -> lesbarer in der DB
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CourseLevel level;

    @Column(nullable = false)
    private Integer maxParticipants;

    @ManyToOne(optional = false)
    private Trainer trainer;

    @ManyToOne(optional = false)
    private CourseCategory category;

    // Detail-Seite: wenn der Kurs geloescht wird, werden die Sessions mitgeloescht
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("startTime")
    private List<CourseSession> sessions = new ArrayList<>();

    protected FitnessCourse() {}

    public FitnessCourse(String title, String description, CourseLevel level, Integer maxParticipants,
                         Trainer trainer, CourseCategory category) {
        this.title = title;
        this.description = description;
        this.level = level;
        this.maxParticipants = maxParticipants;
        this.trainer = trainer;
        this.category = category;
    }

    public void addSession(CourseSession session) {
        sessions.add(session);
        session.setCourse(this);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public CourseLevel getLevel() { return level; }
    public Integer getMaxParticipants() { return maxParticipants; }
    public Trainer getTrainer() { return trainer; }
    public CourseCategory getCategory() { return category; }
    public List<CourseSession> getSessions() { return sessions; }
}
