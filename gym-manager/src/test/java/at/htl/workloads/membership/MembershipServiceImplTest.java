package at.htl.workloads.membership;

import at.htl.error.InvalidRequestException;
import at.htl.error.NotFoundException;
import at.htl.model.member.Member;
import at.htl.model.membership.CreateMembershipRequest;
import at.htl.model.membership.MembershipDTO;
import at.htl.model.membership.Payment;
import at.htl.model.membership.PremiumMembership;
import at.htl.workloads.member.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MembershipServiceImplTest {

    MembershipServiceImpl service;
    Member member;

    @BeforeEach
    void setUp() {
        service = new MembershipServiceImpl();
        service.membershipRepo = mock(MembershipRepository.class);
        service.memberRepo = mock(MemberRepository.class);
        member = new Member("Test", "Member", "test@example.com", null, null);
    }

    @Test
    void renewActiveMembershipExtendsFromOldEnd() {
        LocalDate oldEnd = LocalDate.now().plusDays(10);
        PremiumMembership m = new PremiumMembership(member, LocalDate.now().minusMonths(5), oldEnd,
                new BigDecimal("49.90"), true, 2);
        when(service.membershipRepo.findById(1L)).thenReturn(m);

        MembershipDTO dto = service.renew(1L, 3);

        assertEquals(oldEnd.plusMonths(3), dto.endDate());
        ArgumentCaptor<Payment> captor = ArgumentCaptor.forClass(Payment.class);
        verify(service.membershipRepo).addPayment(captor.capture());
        assertEquals(new BigDecimal("149.70"), captor.getValue().getAmount());
    }

    @Test
    void renewExpiredMembershipStartsToday() {
        PremiumMembership m = new PremiumMembership(member, LocalDate.now().minusYears(1), LocalDate.now().minusDays(20),
                new BigDecimal("49.90"), true, 2);
        when(service.membershipRepo.findById(1L)).thenReturn(m);

        MembershipDTO dto = service.renew(1L, 1);

        assertEquals(LocalDate.now().minusDays(1).plusMonths(1), dto.endDate());
        assertTrue(dto.active());
    }

    @Test
    void renewUnknownThrows() {
        assertThrows(NotFoundException.class, () -> service.renew(99L, 1));
    }

    @Test
    void createStudentWithoutSchoolThrows() {
        when(service.memberRepo.findById(1L)).thenReturn(member);
        var request = new CreateMembershipRequest(1L, "STUDENT", 6, null, null, null, null);

        assertThrows(InvalidRequestException.class, () -> service.create(request));
    }

    @Test
    void createUnknownTypeThrows() {
        when(service.memberRepo.findById(1L)).thenReturn(member);
        var request = new CreateMembershipRequest(1L, "GOLD", 6, null, null, null, null);

        assertThrows(InvalidRequestException.class, () -> service.create(request));
    }
}
