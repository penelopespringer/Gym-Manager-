package at.htl.model.checkin;

import at.htl.model.member.Member;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@NamedQuery(name = CheckIn.ACTIVE_MEMBERS, query = """
        select new at.htl.model.checkin.ActiveMemberDTO(m.id, m.firstName, m.lastName, count(c))
        from CheckIn c join c.member m
        group by m.id, m.firstName, m.lastName
        having count(c) >= :min
        order by count(c) desc
        """)
@NamedQuery(name = CheckIn.OPEN, query = "select c from CheckIn c join fetch c.member where c.checkOutTime is null")
public class CheckIn {
    public static final String ACTIVE_MEMBERS = "CheckIn.activeMembers";
    public static final String OPEN = "CheckIn.open";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Member member;

    @Column(nullable = false)
    private LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;

    protected CheckIn() {}

    public CheckIn(Member member) {
        this.member = member;
        this.checkInTime = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Member getMember() { return member; }
    public LocalDateTime getCheckInTime() { return checkInTime; }
    public LocalDateTime getCheckOutTime() { return checkOutTime; }
    public void setCheckOutTime(LocalDateTime checkOutTime) { this.checkOutTime = checkOutTime; }
}
