package at.htl.workloads.checkin;

import at.htl.model.checkin.ActiveMemberDTO;
import at.htl.model.checkin.CheckInDTO;

import java.util.List;

public interface CheckInService {
    CheckInDTO checkIn(Long memberId);

    CheckInDTO checkOut(Long checkInId);

    List<CheckInDTO> getOpen();

    List<ActiveMemberDTO> getMostActive(long min);
}
