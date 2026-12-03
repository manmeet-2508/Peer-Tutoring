package ca.ufv.tutoring.domain;
import java.time.Instant;
// State pattern: each state controls its permitted behaviour.
public enum AppointmentStatus {
    Booked {
        @Override public AppointmentStatus cancel(Slot slot, Instant now) {
            if (!now.isBefore(slot.start())) throw new IllegalArgumentException("Cancellation deadline passed");
            return Cancelled;
        }
        @Override public AppointmentStatus outcome(Slot slot, Instant now, AppointmentStatus result) {
            if (now.isBefore(slot.end())) throw new IllegalArgumentException("Session has not ended");
            if (result != Completed && result != NoShow) throw new IllegalArgumentException("Invalid outcome");
            return result;
        }
    }, Cancelled, Completed, NoShow;
    public AppointmentStatus cancel(Slot slot, Instant now) { throw new IllegalArgumentException("Only Booked appointments can be cancelled"); }
    public AppointmentStatus outcome(Slot slot, Instant now, AppointmentStatus result) { throw new IllegalArgumentException("Only Booked appointments can receive an outcome"); }
    public boolean blocksSlot() { return this != Cancelled; }
}
