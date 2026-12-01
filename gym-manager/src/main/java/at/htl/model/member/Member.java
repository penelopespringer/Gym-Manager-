package at.htl.model.member;

import at.htl.model.booking.Booking;
import at.htl.model.checkin.CheckIn;
import at.htl.model.membership.Membership;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String firstName;

    @Column(nullable = false, length = 60)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    private LocalDate birthDate;

    @Column(nullable = false)
    private LocalDate joinDate;

    // Address ist keine eigene Tabelle, die Spalten landen direkt in member
    @Embedded
    private Address address;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Membership> memberships = new ArrayList<>();

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Booking> bookings = new ArrayList<>();

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CheckIn> checkIns = new ArrayList<>();

    protected Member() {}

    public Member(String firstName, String lastName, String email, LocalDate birthDate, Address address) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.birthDate = birthDate;
        this.address = address;
        this.joinDate = LocalDate.now();
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getBirthDate() { return birthDate; }
    public LocalDate getJoinDate() { return joinDate; }
    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }
    public List<Membership> getMemberships() { return memberships; }
    public List<Booking> getBookings() { return bookings; }
    public List<CheckIn> getCheckIns() { return checkIns; }
}
