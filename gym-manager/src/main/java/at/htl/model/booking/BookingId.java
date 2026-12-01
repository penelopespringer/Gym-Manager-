package at.htl.model.booking;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

// zusammengesetzter Schluessel: ein Mitglied kann eine Session nur einmal buchen
@Embeddable
public class BookingId implements Serializable {
    private Long memberId;
    private Long sessionId;

    public BookingId() {}

    public BookingId(Long memberId, Long sessionId) {
        this.memberId = memberId;
        this.sessionId = sessionId;
    }

    public Long getMemberId() { return memberId; }
    public Long getSessionId() { return sessionId; }

    // equals und hashCode sind bei Composite Keys Pflicht!
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BookingId that = (BookingId) o;
        return Objects.equals(memberId, that.memberId) && Objects.equals(sessionId, that.sessionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId, sessionId);
    }
}
