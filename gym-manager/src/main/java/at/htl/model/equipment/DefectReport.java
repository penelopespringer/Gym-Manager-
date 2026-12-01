package at.htl.model.equipment;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class DefectReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Equipment equipment;

    @Column(nullable = false, length = 300)
    private String description;

    @Column(nullable = false)
    private LocalDateTime reportedAt;

    private boolean resolved;

    protected DefectReport() {}

    public DefectReport(Equipment equipment, String description) {
        this.equipment = equipment;
        this.description = description;
        this.reportedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Equipment getEquipment() { return equipment; }
    public String getDescription() { return description; }
    public LocalDateTime getReportedAt() { return reportedAt; }
    public boolean isResolved() { return resolved; }
    public void setResolved(boolean resolved) { this.resolved = resolved; }
}
