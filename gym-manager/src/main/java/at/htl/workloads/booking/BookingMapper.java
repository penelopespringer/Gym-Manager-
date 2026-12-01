package at.htl.workloads.booking;

import at.htl.model.booking.Booking;
import at.htl.model.booking.BookingDTO;

public class BookingMapper {
    public static BookingDTO toDto(Booking b) {
        return new BookingDTO(b.getMember().getId(),
                b.getMember().getFirstName() + " " + b.getMember().getLastName(),
                b.getSession().getId(), b.getSession().getCourse().getTitle(), b.getSession().getStartTime(),
                b.getBookedAt(), b.getStatus());
    }
}
