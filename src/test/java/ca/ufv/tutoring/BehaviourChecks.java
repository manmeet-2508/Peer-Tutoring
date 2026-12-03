package ca.ufv.tutoring;
import ca.ufv.tutoring.application.*;
import ca.ufv.tutoring.domain.*;
import ca.ufv.tutoring.infrastructure.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
public final class BehaviourChecks {
    static final Instant NOW=Instant.parse("2026-12-03T18:00:00Z");
    static final Student S1=new Student("S1","Sample One"), S2=new Student("S2","Sample Two");
    static class Fixture {
        final MemoryStore store=new MemoryStore();
        final Slot future=new Slot("F","T1",NOW.plusSeconds(3600),NOW.plusSeconds(7200));
        final Slot past=new Slot("P","T1",NOW.minusSeconds(7200),NOW.minusSeconds(3600));
        final TutoringService service=new TutoringService(store,store,store,Clock.fixed(NOW,ZoneOffset.UTC));
        Fixture(){store.seedTutor(new Tutor("T1","Tutor",Set.of("COMP 371"),true));store.seedSlot(future);store.seedSlot(past);}
        Appointment book(){return service.book(S1,"F","COMP 371");}
        Appointment pastBooking(){Appointment a=new Appointment("old","S1","P","COMP 371",AppointmentStatus.Booked);store.insertIfFree(a);return a;}
    }
    static void check(boolean value){if(!value)throw new AssertionError("Check failed");}
    static void rejects(Runnable action){try{action.run();}catch(IllegalArgumentException e){return;}throw new AssertionError("Expected rejection");}
    public static void search(){Fixture f=new Fixture();check(f.service.search("comp 371").equals(List.of(f.future)));check(f.service.search("MATH 111").isEmpty());}
    public static void book(){Fixture f=new Fixture();Appointment a=f.book();check(a.status()==AppointmentStatus.Booked);check(f.service.studentHistory("S1").equals(List.of(a)));check(f.service.search("COMP 371").isEmpty());}
    public static void occupied(){Fixture f=new Fixture();f.book();rejects(()->f.service.book(S2,"F","COMP 371"));check(f.store.appointments().size()==1);}
    public static void cancelAndRebook(){Fixture f=new Fixture();Appointment a=f.book();check(f.service.cancel("S1",a.id()).status()==AppointmentStatus.Cancelled);check(f.service.search("COMP 371").size()==1);f.service.book(S2,"F","COMP 371");check(f.store.appointments().size()==2);}
    public static void ownershipAndDeadline(){Fixture f=new Fixture();Appointment a=f.book();rejects(()->f.service.cancel("S2",a.id()));rejects(()->f.service.cancel("S1",f.pastBooking().id()));rejects(()->f.service.book(S1,"P","COMP 371"));}
    public static void inactiveAndUpdate(){Fixture f=new Fixture();Appointment a=f.book();f.service.updateTutor("T1","Updated",Set.of("math 111"),false);check(f.service.studentHistory("S1").equals(List.of(a)));check(f.service.tutorHistory("T1").equals(List.of(a)));check(f.service.search("MATH 111").isEmpty());rejects(()->f.service.book(S2,"F","MATH 111"));f.service.cancel("S1",a.id());f.service.updateTutor("T1","Updated",Set.of("math 111"),true);check(f.service.search("MATH 111").size()==1);check(f.service.tutorName("T1").equals("Updated"));rejects(()->f.service.book(S2,"F","COMP 371"));}
    public static void outcomes(){Fixture f=new Fixture();Appointment future=f.book(), past=f.pastBooking();rejects(()->f.service.outcome("T1",future.id(),AppointmentStatus.Completed));rejects(()->f.service.outcome("T2",past.id(),AppointmentStatus.Completed));check(f.service.outcome("T1",past.id(),AppointmentStatus.Completed).status()==AppointmentStatus.Completed);rejects(()->f.service.outcome("T1",past.id(),AppointmentStatus.NoShow));Fixture g=new Fixture();check(g.service.outcome("T1",g.pastBooking().id(),AppointmentStatus.NoShow).status()==AppointmentStatus.NoShow);}
    public static void concurrent() throws Exception {Fixture f=new Fixture();TutoringService other=new TutoringService(f.store,f.store,f.store,Clock.fixed(NOW,ZoneOffset.UTC));try(ExecutorService pool=Executors.newFixedThreadPool(2)){CountDownLatch start=new CountDownLatch(1);Future<Boolean> a=pool.submit(()->attempt(f.service,S1,start)),b=pool.submit(()->attempt(other,S2,start));start.countDown();check(a.get()!=b.get());check(f.store.appointments().size()==1);}}
    static boolean attempt(TutoringService s,Student student,CountDownLatch start) throws InterruptedException {start.await();try{s.book(student,"F","COMP 371");return true;}catch(IllegalArgumentException e){return false;}}
    public static void seed(){Clock c=Clock.fixed(NOW,ZoneOffset.UTC);try(var s=new MemoryStoreFactory().open(c)){SampleData.seed(s,c);check(s.slots().size()==6);check(s.slots().stream().allMatch(x->x.start().isAfter(NOW)));s.saveTutor(new Tutor("T1","Changed",Set.of("MATH 111"),false));SampleData.seed(s,c);check(!s.tutor("T1").orElseThrow().active());}}
    public static void main(String[] args) throws Exception {search();System.out.println("PASS search");book();System.out.println("PASS book");occupied();System.out.println("PASS occupied");cancelAndRebook();System.out.println("PASS cancel and rebook");ownershipAndDeadline();System.out.println("PASS ownership and deadline");inactiveAndUpdate();System.out.println("PASS inactive and update");outcomes();System.out.println("PASS outcomes");concurrent();System.out.println("PASS concurrent");seed();System.out.println("PASS seed");System.out.println("9 behaviour groups passed");}
}
