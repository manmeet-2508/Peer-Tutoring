package ca.ufv.tutoring.domain;
import java.time.Instant;
public record Appointment(String id, String studentId, String slotId, String subject, AppointmentStatus status) {
    public Appointment cancel(String student, Slot slot, Instant now) {
        if (!studentId.equals(student)) throw new IllegalArgumentException("Appointment belongs to another student");
        return new Appointment(id, studentId, slotId, subject, status.cancel(slot, now));
    }
    public Appointment recordOutcome(String tutor, Slot slot, Instant now, AppointmentStatus result) {
        if (!slot.tutorId().equals(tutor)) throw new IllegalArgumentException("Appointment belongs to another tutor");
        return new Appointment(id, studentId, slotId, subject, status.outcome(slot, now, result));
    }
}
