package ca.ufv.tutoring.application;
import ca.ufv.tutoring.domain.*;
import ca.ufv.tutoring.repository.*;
import java.time.*;
import java.util.*;
public final class TutoringService {
    private final TutorRepository tutors;
    private final SlotRepository slots;
    private final AppointmentRepository appointments;
    private final Clock clock;
    public TutoringService(TutorRepository tutors, SlotRepository slots, AppointmentRepository appointments, Clock clock) {
        this.tutors=tutors; this.slots=slots; this.appointments=appointments; this.clock=clock;
    }
    private Tutor tutor(String id) { return tutors.tutor(id).orElseThrow(() -> new IllegalArgumentException("Unknown tutor")); }
    private Slot slot(String id) { return slots.slot(id).orElseThrow(() -> new IllegalArgumentException("Unknown slot")); }
    private Appointment appointment(String id) { return appointments.appointment(id).orElseThrow(() -> new IllegalArgumentException("Unknown appointment")); }
    public List<Slot> search(String subject) {
        Instant now=clock.instant();
        Set<String> occupied=new HashSet<>();
        appointments.appointments().stream().filter(a->a.status().blocksSlot()).forEach(a->occupied.add(a.slotId()));
        return slots.slots().stream().filter(s->s.start().isAfter(now) && !occupied.contains(s.id()))
            .filter(s->tutors.tutor(s.tutorId()).filter(t->t.active() && t.subjects().contains(normalize(subject))).isPresent())
            .sorted(Comparator.comparing(Slot::start).thenComparing(Slot::id)).toList();
    }
    public synchronized Appointment book(Student student, String slotId, String subject) {
        Slot s=slot(slotId); Tutor t=tutor(s.tutorId());
        if (!s.start().isAfter(clock.instant())) throw new IllegalArgumentException("Slot must be in the future");
        if (!t.active() || !t.subjects().contains(normalize(subject))) throw new IllegalArgumentException("Tutor is inactive or not approved for subject");
        Appointment a=new Appointment(UUID.randomUUID().toString(),student.id(),s.id(),normalize(subject),AppointmentStatus.Booked);
        if (!appointments.insertIfFree(a)) throw new IllegalArgumentException("Slot is already occupied");
        return a;
    }
    public List<Appointment> studentHistory(String studentId) { return appointments.appointments().stream().filter(a->a.studentId().equals(studentId)).toList(); }
    public List<Appointment> tutorHistory(String tutorId) { return appointments.appointments().stream().filter(a->slot(a.slotId()).tutorId().equals(tutorId)).toList(); }
    public Appointment cancel(String studentId,String id) {
        Appointment old=appointment(id); Appointment changed=old.cancel(studentId,slot(old.slotId()),clock.instant());
        if (!appointments.replaceIfBooked(changed)) throw new IllegalArgumentException("Appointment changed; refresh history");
        return changed;
    }
    public Appointment outcome(String tutorId,String id,AppointmentStatus result) {
        Appointment old=appointment(id); Appointment changed=old.recordOutcome(tutorId,slot(old.slotId()),clock.instant(),result);
        if (!appointments.replaceIfBooked(changed)) throw new IllegalArgumentException("Appointment changed; refresh history");
        return changed;
    }
    public synchronized void updateTutor(String id,String name,Set<String> subjects,boolean active) {
        tutor(id); if (name.isBlank() || subjects.isEmpty() || subjects.stream().anyMatch(String::isBlank)) throw new IllegalArgumentException("Name and approved subjects are required");
        Set<String> cleaned=new TreeSet<>(); subjects.forEach(s->cleaned.add(normalize(s)));
        tutors.saveTutor(new Tutor(id,name.trim(),cleaned,active));
    }
    public List<Tutor> tutors() { return tutors.tutors(); }
    public Slot getSlot(String id) { return slot(id); }
    public String tutorName(String id) { return tutor(id).name(); }
    private static String normalize(String s) { return s.trim().toUpperCase(Locale.ROOT); }
}
