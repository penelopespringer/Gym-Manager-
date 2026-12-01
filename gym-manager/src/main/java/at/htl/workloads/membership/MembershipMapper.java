package at.htl.workloads.membership;

import at.htl.model.membership.Membership;
import at.htl.model.membership.MembershipDTO;
import at.htl.model.membership.Payment;
import at.htl.model.membership.PaymentDTO;

import java.time.LocalDate;

public class MembershipMapper {
    public static MembershipDTO toDto(Membership m) {
        return new MembershipDTO(m.getId(), m.getType(), m.getMember().getId(),
                m.getMember().getFirstName() + " " + m.getMember().getLastName(),
                m.getStartDate(), m.getEndDate(), m.getMonthlyFee(), m.isActive(LocalDate.now()));
    }

    public static PaymentDTO toDto(Payment p) {
        return new PaymentDTO(p.getId(), p.getMembership().getId(), p.getAmount(), p.getPaidAt());
    }
}
