package ca.ufv.tutoring.application;
import ca.ufv.tutoring.domain.*;
import ca.ufv.tutoring.repository.Store;
import java.time.*;
import java.util.Set;
public final class SampleData {
    private SampleData() {}
    public static void seed(Store store, Clock clock) {
        store.seedTutor(new Tutor("T1","Alex Chen",Set.of("COMP 371","COMP 381"),true));
        store.seedTutor(new Tutor("T2","Jordan Lee",Set.of("COMP 371","MATH 111"),true));
        Instant first=clock.instant().atZone(ZoneId.of("America/Vancouver")).toLocalDate().plusDays(1).atTime(10,0).atZone(ZoneId.of("America/Vancouver")).toInstant();
        for (int i=0;i<3;i++) for (String tutor:new String[]{"T1","T2"}) {
            Instant start=first.plus(i*24L,java.time.temporal.ChronoUnit.HOURS);
            store.seedSlot(new Slot(tutor+"-"+start.getEpochSecond(),tutor,start,start.plusSeconds(3600)));
        }
    }
    // Optional demonstration fixture: one elapsed, still-Booked session.
    public static void seedOutcomeDemo(Store store, Clock clock) {
        Instant end=clock.instant().truncatedTo(java.time.temporal.ChronoUnit.HOURS).minusSeconds(3600);
        String id="DEMO-"+end.getEpochSecond();
        store.seedSlot(new Slot(id,"T1",end.minusSeconds(3600),end));
        if (store.appointment(id).isEmpty()) store.insertIfFree(new Appointment(id,"S1",id,"COMP 371",AppointmentStatus.Booked));
    }
}
