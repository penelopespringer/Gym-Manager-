package at.htl.workloads.membership;

import at.htl.error.InvalidRequestException;
import at.htl.error.NotFoundException;
import at.htl.model.member.Member;
import at.htl.model.membership.*;
import at.htl.workloads.member.MemberRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class MembershipServiceImpl implements MembershipService {
    // Preise sind fix (eigentlich sollten die in die DB...)
    static final BigDecimal BASIC_FEE = new BigDecimal("29.90");
    static final BigDecimal PREMIUM_FEE = new BigDecimal("49.90");
    static final BigDecimal STUDENT_FEE = new BigDecimal("19.90");

    @Inject
    MembershipRepository membershipRepo;
    @Inject
    MemberRepository memberRepo;

    @Override
    @Transactional
    public MembershipDTO create(CreateMembershipRequest r) {
        Member member = memberRepo.findById(r.memberId());
        if (member == null) throw new NotFoundException("Member not found");

        LocalDate today = LocalDate.now();
        if (membershipRepo.findActive(member, today) != null) {
            throw new InvalidRequestException("Member already has an active membership, renew it instead");
        }
        LocalDate end = today.plusMonths(r.months()).minusDays(1);

        Membership m = switch (r.type().toUpperCase()) {
            case "BASIC" -> new BasicMembership(member, today, end, BASIC_FEE,
                    r.maxBookingsPerMonth() == null ? 4 : r.maxBookingsPerMonth());
            case "PREMIUM" -> new PremiumMembership(member, today, end, PREMIUM_FEE,
                    r.saunaAccess() == null ? true : r.saunaAccess(),
                    r.guestPasses() == null ? 2 : r.guestPasses());
            case "STUDENT" -> {
                if (r.schoolName() == null || r.schoolName().isBlank()) {
                    throw new InvalidRequestException("schoolName required for student membership");
                }
                yield new StudentMembership(member, today, end, STUDENT_FEE, r.schoolName());
            }
            default -> throw new InvalidRequestException("Unknown membership type " + r.type());
        };
        membershipRepo.add(m);
        membershipRepo.addPayment(new Payment(m, m.getMonthlyFee().multiply(BigDecimal.valueOf(r.months()))));
        return MembershipMapper.toDto(m);
    }

    @Override
    public List<MembershipDTO> getForMember(Long memberId) {
        if (memberRepo.findById(memberId) == null) throw new NotFoundException("Member not found");
        return membershipRepo.findByMember(memberId).stream().map(MembershipMapper::toDto).toList();
    }

    // Update-Use-Case: bestehende (managed) Mitgliedschaft wird veraendert + Zahlung angelegt
    @Override
    @Transactional
    public MembershipDTO renew(Long membershipId, int months) {
        if (months < 1) throw new InvalidRequestException("months must be >= 1");
        Membership m = membershipRepo.findById(membershipId);
        if (m == null) throw new NotFoundException("Membership not found");

        // wenn schon abgelaufen, ab heute verlaengern, sonst ab dem alten Ende
        LocalDate base = m.getEndDate().isBefore(LocalDate.now()) ? LocalDate.now().minusDays(1) : m.getEndDate();
        m.setEndDate(base.plusMonths(months));

        Payment p = new Payment(m, m.getMonthlyFee().multiply(BigDecimal.valueOf(months)));
        membershipRepo.addPayment(p);
        // kein persist/merge fuer m noetig -> dirty checking
        return MembershipMapper.toDto(m);
    }

    @Override
    public List<MembershipDTO> getExpiring(int days, String type) {
        LocalDate today = LocalDate.now();
        return membershipRepo.findExpiring(today, today.plusDays(days), type == null ? null : type.toUpperCase())
                .stream().map(MembershipMapper::toDto).toList();
    }

    @Override
    public List<PaymentDTO> getPayments(Long membershipId) {
        return membershipRepo.findPayments(membershipId).stream().map(MembershipMapper::toDto).toList();
    }

    @Override
    public List<MonthlyRevenueDTO> getRevenuePerMonth() {
        return membershipRepo.revenuePerMonth();
    }
}
