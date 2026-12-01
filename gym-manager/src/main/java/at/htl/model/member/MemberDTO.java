package at.htl.model.member;

import java.time.LocalDate;

public record MemberDTO(
        Long id,
        String firstName,
        String lastName,
        String email,
        LocalDate birthDate,
        LocalDate joinDate,
        String street,
        String zip,
        String city
) {
}
