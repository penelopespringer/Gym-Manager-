package at.htl.model.membership;

import at.htl.model.member.Member;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("BASIC")
public class BasicMembership extends Membership {
    // bei SINGLE_TABLE muessen die Spalten der Unterklassen nullable sein!
    private Integer maxBookingsPerMonth;

    protected BasicMembership() {}

    public BasicMembership(Member member, LocalDate start, LocalDate end, BigDecimal fee, Integer maxBookingsPerMonth) {
        super(member, start, end, fee);
        this.maxBookingsPerMonth = maxBookingsPerMonth;
    }

    @Override
    public String getType() { return "BASIC"; }

    public Integer getMaxBookingsPerMonth() { return maxBookingsPerMonth; }
}
