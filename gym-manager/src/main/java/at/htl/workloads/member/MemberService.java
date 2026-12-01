package at.htl.workloads.member;

import at.htl.model.member.CreateMemberRequest;
import at.htl.model.member.MemberDTO;
import at.htl.model.member.UpdateMemberRequest;

import java.util.List;

public interface MemberService {
    List<MemberDTO> getAll();

    MemberDTO getById(Long id);

    MemberDTO create(CreateMemberRequest request);

    MemberDTO update(Long id, UpdateMemberRequest request);

    void delete(Long id);
}
