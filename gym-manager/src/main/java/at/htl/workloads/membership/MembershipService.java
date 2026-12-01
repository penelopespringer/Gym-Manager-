package at.htl.workloads.membership;

import at.htl.model.membership.CreateMembershipRequest;
import at.htl.model.membership.MembershipDTO;
import at.htl.model.membership.MonthlyRevenueDTO;
import at.htl.model.membership.PaymentDTO;

import java.util.List;

public interface MembershipService {
    MembershipDTO create(CreateMembershipRequest request);

    List<MembershipDTO> getForMember(Long memberId);

    MembershipDTO renew(Long membershipId, int months);

    List<MembershipDTO> getExpiring(int days, String type);

    List<PaymentDTO> getPayments(Long membershipId);

    List<MonthlyRevenueDTO> getRevenuePerMonth();
}
