package ca.ufv.tutoring.infrastructure;
import ca.ufv.tutoring.domain.*;
import ca.ufv.tutoring.repository.Store;
import java.util.*;
public final class MemoryStore implements Store {
    private final Map<String,Tutor> tutors = new LinkedHashMap<>();
    private final Map<String,Slot> slots = new LinkedHashMap<>();
    private final Map<String,Appointment> appointments = new LinkedHashMap<>();
    public synchronized Optional<Tutor> tutor(String id) { return Optional.ofNullable(tutors.get(id)); }
    public synchronized List<Tutor> tutors() { return List.copyOf(tutors.values()); }
    public synchronized void saveTutor(Tutor tutor) { tutors.put(tutor.id(), tutor); }
    public synchronized void seedTutor(Tutor tutor) { tutors.putIfAbsent(tutor.id(), tutor); }
    public synchronized Optional<Slot> slot(String id) { return Optional.ofNullable(slots.get(id)); }
    public synchronized List<Slot> slots() { return List.copyOf(slots.values()); }
    public synchronized void seedSlot(Slot slot) { slots.putIfAbsent(slot.id(), slot); }
    public synchronized Optional<Appointment> appointment(String id) { return Optional.ofNullable(appointments.get(id)); }
    public synchronized List<Appointment> appointments() { return List.copyOf(appointments.values()); }
    public synchronized boolean insertIfFree(Appointment a) {
        if (appointments.containsKey(a.id()) || appointments.values().stream().anyMatch(x -> x.slotId().equals(a.slotId()) && x.status().blocksSlot())) return false;
        appointments.put(a.id(), a); return true;
    }
    public synchronized boolean replaceIfBooked(Appointment a) {
        Appointment old = appointments.get(a.id());
        if (old == null || old.status() != AppointmentStatus.Booked) return false;
        appointments.put(a.id(), a); return true;
    }
}
