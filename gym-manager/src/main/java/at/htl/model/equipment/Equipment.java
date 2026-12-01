package at.htl.model.equipment;

import at.htl.model.course.Room;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Equipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne
    private Room room;

    private LocalDate purchaseDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EquipmentStatus status = EquipmentStatus.AVAILABLE;

    @OneToMany(mappedBy = "equipment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DefectReport> defects = new ArrayList<>();

    protected Equipment() {}

    public Equipment(String name, Room room, LocalDate purchaseDate) {
        this.name = name;
        this.room = room;
        this.purchaseDate = purchaseDate;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Room getRoom() { return room; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public EquipmentStatus getStatus() { return status; }
    public void setStatus(EquipmentStatus status) { this.status = status; }
    public List<DefectReport> getDefects() { return defects; }
}
