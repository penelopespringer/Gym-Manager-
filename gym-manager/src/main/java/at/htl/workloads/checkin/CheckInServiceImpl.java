package at.htl.workloads.checkin;

import at.htl.error.InvalidRequestException;
import at.htl.error.NotFoundException;
import at.htl.model.checkin.ActiveMemberDTO;
import at.htl.model.checkin.CheckIn;
import at.htl.model.checkin.CheckInDTO;
import at.htl.model.member.Member;
import at.htl.workloads.member.MemberRepository;
import at.htl.workloads.membership.MembershipRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class CheckInServiceImpl implements CheckInService {
    @Inject
    CheckInRepository checkInRepo;
    @Inject
    MemberRepository memberRepo;
    @Inject
    MembershipRepository membershipRepo;

    @Override
    @Transactional
    public CheckInDTO checkIn(Long memberId) {
        Member member = memberRepo.findById(memberId);
        if (member == null) throw new NotFoundException("Member not found");
        if (membershipRepo.findActive(member, LocalDate.now()) == null) {
            throw new InvalidRequestException("No active membership");
        }
        if (checkInRepo.hasOpenCheckIn(member)) {
            throw new InvalidRequestException("Member is already checked in");
        }
        CheckIn c = new CheckIn(member);
        checkInRepo.add(c);
        return toDto(c);
    }

    @Override
    @Transactional
    public CheckInDTO checkOut(Long checkInId) {
        CheckIn c = checkInRepo.findById(checkInId);
        if (c == null) throw new NotFoundException("CheckIn not found");
        if (c.getCheckOutTime() != null) throw new InvalidRequestException("Already checked out");
        c.setCheckOutTime(LocalDateTime.now());
        return toDto(c);
    }

    @Override
    public List<CheckInDTO> getOpen() {
        return checkInRepo.findOpen().stream().map(this::toDto).toList();
    }

    @Override
    public List<ActiveMemberDTO> getMostActive(long min) {
        return checkInRepo.mostActive(min);
    }

    // kein eigener Mapper, ist ja nur eine Methode
    private CheckInDTO toDto(CheckIn c) {
        return new CheckInDTO(c.getId(), c.getMember().getId(),
                c.getMember().getFirstName() + " " + c.getMember().getLastName(),
                c.getCheckInTime(), c.getCheckOutTime());
    }
}
