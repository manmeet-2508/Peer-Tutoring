package ca.ufv.tutoring;
import ca.ufv.tutoring.application.TutoringService;
import ca.ufv.tutoring.domain.*;
import ca.ufv.tutoring.infrastructure.MongoStore;
import com.mongodb.client.MongoClients;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
@EnabledIfEnvironmentVariable(named="RUN_MONGO_TESTS",matches="true")
class MongoIntegrationTest {
 @Test void concurrentBookingCancellationAndRestart() throws Exception {
  String uri=System.getenv().getOrDefault("MONGODB_URI","mongodb://localhost:27017");
  String db="tutoring_test_"+UUID.randomUUID().toString().replace("-","");
  Clock clock=Clock.fixed(BehaviourChecks.NOW,ZoneOffset.UTC);
  try {
   String winner;
   try(var a=new MongoStore(uri,db);var b=new MongoStore(uri,db);var pool=Executors.newFixedThreadPool(2)) {
    a.seedTutor(new Tutor("T1","Tutor",Set.of("COMP 371"),true));
    a.seedSlot(new Slot("F","T1",clock.instant().plusSeconds(3600),clock.instant().plusSeconds(7200)));
    var x=new TutoringService(a,a,a,clock);var y=new TutoringService(b,b,b,clock);
    CountDownLatch start=new CountDownLatch(1);
    var one=pool.submit(()->BehaviourChecks.attempt(x,BehaviourChecks.S1,start));
    var two=pool.submit(()->BehaviourChecks.attempt(y,BehaviourChecks.S2,start));
    start.countDown();assertNotEquals(one.get(),two.get());assertEquals(1,a.appointments().size());
    Appointment booked=a.appointments().getFirst();winner=booked.id();x.cancel(booked.studentId(),winner);y.book(BehaviourChecks.S2,"F","COMP 371");
   }
   try(var reopened=new MongoStore(uri,db)){assertEquals(2,reopened.appointments().size());assertEquals(AppointmentStatus.Cancelled,reopened.appointment(winner).orElseThrow().status());assertEquals(1,reopened.appointments().stream().filter(q->q.status()==AppointmentStatus.Booked).count());}
  } finally {try(var client=MongoClients.create(uri)){client.getDatabase(db).drop();}}
 }
}
