package at.htl.model.member;

// alles optional, nur was nicht null ist wird geaendert
public record UpdateMemberRequest(
        String email,
        String street,
        String zip,
        String city
) {
}
