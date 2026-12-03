package ca.ufv.tutoring.repository;
import ca.ufv.tutoring.domain.*;
import java.util.*;
public interface AppointmentRepository {
    List<Appointment> appointments();
    Optional<Appointment> appointment(String id);
    boolean insertIfFree(Appointment appointment);
    boolean replaceIfBooked(Appointment appointment);
}
