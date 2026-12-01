package at.htl.workloads.member;

import at.htl.error.DuplicateException;
import at.htl.error.NotFoundException;
import at.htl.model.member.Address;
import at.htl.model.member.CreateMemberRequest;
import at.htl.model.member.Member;
import at.htl.model.member.MemberDTO;
import at.htl.model.member.UpdateMemberRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class MemberServiceImpl implements MemberService {
    @Inject
    MemberRepository memberRepo;

    @Override
    public List<MemberDTO> getAll() {
        return memberRepo.findAll().stream().map(MemberMapper::toDto).toList();
    }

    @Override
    public MemberDTO getById(Long id) {
        return MemberMapper.toDto(findMember(id));
    }

    @Override
    @Transactional
    public MemberDTO create(CreateMemberRequest r) {
        if (memberRepo.findByEmail(r.email()) != null) {
            throw new DuplicateException("Email already used");
        }
        Member m = new Member(r.firstName(), r.lastName(), r.email(), r.birthDate(),
                new Address(r.street(), r.zip(), r.city()));
        memberRepo.add(m);
        return MemberMapper.toDto(m);
    }

    // Update: das Entity ist managed, deshalb reicht es die Setter aufzurufen.
    // Hibernate merkt die Aenderung (dirty checking) und macht beim Commit ein UPDATE
    @Override
    @Transactional
    public MemberDTO update(Long id, UpdateMemberRequest r) {
        Member m = findMember(id);
        if (r.email() != null && !r.email().equalsIgnoreCase(m.getEmail())) {
            if (memberRepo.findByEmail(r.email()) != null) {
                throw new DuplicateException("Email already used");
            }
            m.setEmail(r.email());
        }
        if (r.street() != null || r.zip() != null || r.city() != null) {
            Address a = m.getAddress() == null ? new Address() : m.getAddress();
            if (r.street() != null) a.setStreet(r.street());
            if (r.zip() != null) a.setZip(r.zip());
            if (r.city() != null) a.setCity(r.city());
            m.setAddress(a);
        }
        return MemberMapper.toDto(m);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        memberRepo.delete(findMember(id));
    }

    private Member findMember(Long id) {
        Member m = memberRepo.findById(id);
        if (m == null) throw new NotFoundException("Member not found");
        return m;
    }
}
