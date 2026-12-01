package at.htl.workloads.booking;

import at.htl.model.booking.BookingDTO;
import at.htl.model.booking.CreateBookingRequest;

import java.util.List;

public interface BookingService {
    BookingDTO book(CreateBookingRequest request);

    BookingDTO cancel(Long memberId, Long sessionId);

    BookingDTO markAttended(Long memberId, Long sessionId);

    List<BookingDTO> getForMember(Long memberId);

    List<BookingDTO> getForSession(Long sessionId);
}
