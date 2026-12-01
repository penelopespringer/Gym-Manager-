package at.htl.workloads.member;

import at.htl.model.member.Address;
import at.htl.model.member.Member;
import at.htl.model.member.MemberDTO;

public class MemberMapper {
    public static MemberDTO toDto(Member m) {
        Address a = m.getAddress();
        return new MemberDTO(m.getId(), m.getFirstName(), m.getLastName(), m.getEmail(), m.getBirthDate(),
                m.getJoinDate(),
                a == null ? null : a.getStreet(),
                a == null ? null : a.getZip(),
                a == null ? null : a.getCity());
    }
}
