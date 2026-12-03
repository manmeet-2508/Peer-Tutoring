package ca.ufv.tutoring.presentation;
import ca.ufv.tutoring.application.TutoringService;
import ca.ufv.tutoring.domain.*;
import java.util.*;
import java.time.ZoneId;
public final class ConsoleUI {
    private final TutoringService service;
    private final Scanner in;
    public ConsoleUI(TutoringService service, Scanner in) { this.service=service; this.in=in; }
    private String ask(String prompt) { System.out.print(prompt+": "); return in.nextLine().trim(); }
    private String student() { String s=ask("Student ID (S1 or S2)"); if (!Set.of("S1","S2").contains(s)) throw new IllegalArgumentException("Unknown sample student"); return s; }
    private String tutor() { String t=ask("Tutor ID (T1 or T2)"); if (service.tutors().stream().noneMatch(x->x.id().equals(t))) throw new IllegalArgumentException("Unknown tutor"); return t; }
    private String time(java.time.Instant i) { return i.atZone(ZoneId.of("America/Vancouver")).toLocalDateTime().toString(); }
    private void printSlots(List<Slot> list) { if (list.isEmpty()) System.out.println("No available slots"); list.forEach(s->System.out.printf("%s | %s | %s - %s PT%n",s.id(),service.tutorName(s.tutorId()),time(s.start()),time(s.end()))); }
    private void printAppointments(List<Appointment> list) { if(list.isEmpty()) System.out.println("No appointments"); list.forEach(a->{Slot s=service.getSlot(a.slotId()); System.out.printf("%s | student %s | %s | %s | %s PT | %s%n",a.id(),a.studentId(),a.subject(),service.tutorName(s.tutorId()),time(s.start()),a.status());}); }
    public void run() {
        System.out.println("Peer Tutoring Appointment System — sample roles, no authentication");
        while (in.hasNextLine()) {
            System.out.println("\n1 Search slots  2 Book  3 Student history/cancel  4 Tutor history/outcome  5 Update tutor  0 Exit");
            try {
                switch (ask("Choose")) {
                    case "0" -> { return; }
                    case "1" -> printSlots(service.search(ask("Subject (e.g. COMP 371)")));
                    case "2" -> { String id=student(), subject=ask("Subject"); printSlots(service.search(subject)); String slot=ask("Slot ID"); System.out.println("Booked: "+service.book(new Student(id,id),slot,subject).id()); }
                    case "3" -> { String id=student(); printAppointments(service.studentHistory(id)); String a=ask("Appointment ID to cancel (blank to return)"); if(!a.isBlank()) System.out.println(service.cancel(id,a).status()); }
                    case "4" -> { String id=tutor(); printAppointments(service.tutorHistory(id)); String a=ask("Appointment ID for outcome (blank to return)"); if(!a.isBlank()) { String result=ask("Outcome (Completed or NoShow)"); System.out.println(service.outcome(id,a,AppointmentStatus.valueOf(result)).status()); } }
                    case "5" -> { service.tutors().forEach(System.out::println); String id=tutor(), name=ask("Name"), subjects=ask("Approved subjects (comma separated)"), active=ask("Active (true/false)"); if(!Set.of("true","false").contains(active)) throw new IllegalArgumentException("Enter true or false"); service.updateTutor(id,name,new HashSet<>(Arrays.asList(subjects.split(",",-1))),Boolean.parseBoolean(active)); System.out.println("Tutor updated"); }
                    default -> System.out.println("Unknown choice");
                }
            } catch (IllegalArgumentException ex) { System.out.println("Rejected: "+ex.getMessage()); }
              catch (NoSuchElementException ex) { return; }
        }
    }
}
