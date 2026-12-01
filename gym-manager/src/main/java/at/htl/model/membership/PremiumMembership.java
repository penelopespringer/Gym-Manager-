package at.htl.model.membership;

import at.htl.model.member.Member;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("PREMIUM")
public class PremiumMembership extends Membership {
    private Boolean saunaAccess;
    private Integer guestPasses;

    protected PremiumMembership() {}

    public PremiumMembership(Member member, LocalDate start, LocalDate end, BigDecimal fee, Boolean saunaAccess, Integer guestPasses) {
        super(member, start, end, fee);
        this.saunaAccess = saunaAccess;
        this.guestPasses = guestPasses;
    }

    @Override
    public String getType() { return "PREMIUM"; }

    public Boolean getSaunaAccess() { return saunaAccess; }
    public Integer getGuestPasses() { return guestPasses; }
}
