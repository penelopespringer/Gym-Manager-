package at.htl.model.membership;

import at.htl.model.member.Member;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("STUDENT")
public class StudentMembership extends Membership {
    private String schoolName;

    protected StudentMembership() {}

    public StudentMembership(Member member, LocalDate start, LocalDate end, BigDecimal fee, String schoolName) {
        super(member, start, end, fee);
        this.schoolName = schoolName;
    }

    @Override
    public String getType() { return "STUDENT"; }

    public String getSchoolName() { return schoolName; }
}
