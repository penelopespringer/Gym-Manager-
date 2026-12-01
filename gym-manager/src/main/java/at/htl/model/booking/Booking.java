package at.htl.model.booking;

import at.htl.model.course.CourseSession;
import at.htl.model.member.Member;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Booking {
    @EmbeddedId
    private BookingId id;

    // @MapsId: die Spalte member_id ist gleichzeitig Teil vom Primary Key und Foreign Key
    @ManyToOne(optional = false)
    @MapsId("memberId")
    private Member member;

    @ManyToOne(optional = false)
    @MapsId("sessionId")
    private CourseSession session;

    @Column(nullable = false)
    private LocalDateTime bookedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;

    protected Booking() {}

    public Booking(Member member, CourseSession session, BookingStatus status) {
        this.id = new BookingId(member.getId(), session.getId());
        this.member = member;
        this.session = session;
        this.status = status;
        this.bookedAt = LocalDateTime.now();
    }

    public BookingId getId() { return id; }
    public Member getMember() { return member; }
    public CourseSession getSession() { return session; }
    public LocalDateTime getBookedAt() { return bookedAt; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
}
