package at.htl.model.course;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Trainer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String firstName;
    @Column(nullable = false, length = 60)
    private String lastName;

    private String specialization;

    @Column(precision = 8, scale = 2)
    private BigDecimal hourlyRate;

    @OneToMany(mappedBy = "trainer")
    private List<FitnessCourse> courses = new ArrayList<>();

    protected Trainer() {}

    public Trainer(String firstName, String lastName, String specialization, BigDecimal hourlyRate) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.specialization = specialization;
        this.hourlyRate = hourlyRate;
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getSpecialization() { return specialization; }
    public BigDecimal getHourlyRate() { return hourlyRate; }
    public List<FitnessCourse> getCourses() { return courses; }
}
