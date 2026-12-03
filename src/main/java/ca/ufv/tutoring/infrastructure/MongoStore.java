package ca.ufv.tutoring.infrastructure;
import ca.ufv.tutoring.domain.*;
import ca.ufv.tutoring.repository.Store;
import com.mongodb.MongoWriteException;
import com.mongodb.client.*;
import com.mongodb.client.model.*;
import org.bson.Document;
import java.util.*;
import static com.mongodb.client.model.Filters.*;
public final class MongoStore implements Store {
    private final MongoClient client;
    private final MongoCollection<Document> tutors, slots, appointments;
    public MongoStore(String uri, String database) {
        client = MongoClients.create(uri);
        try {
            MongoDatabase db = client.getDatabase(database);
            db.runCommand(new Document("ping", 1));
            tutors = db.getCollection("tutors"); slots = db.getCollection("slots"); appointments = db.getCollection("appointments");
            appointments.createIndex(Indexes.ascending("slotId"), new IndexOptions().unique(true)
                .name("one_non_cancelled_booking").partialFilterExpression(eq("blocking", true)));
        } catch (RuntimeException ex) { client.close(); throw ex; }
    }
    private static Document doc(Tutor t) { return new Document("_id", t.id()).append("name", t.name()).append("subjects", new ArrayList<>(t.subjects())).append("active", t.active()); }
    private static Tutor tutorFrom(Document d) { return new Tutor(d.getString("_id"), d.getString("name"), new HashSet<>(d.getList("subjects", String.class)), d.getBoolean("active")); }
    private static Slot slotFrom(Document d) { return new Slot(d.getString("_id"), d.getString("tutorId"), d.getDate("start").toInstant(), d.getDate("end").toInstant()); }
    private static Document doc(Appointment a) { return new Document("_id", a.id()).append("studentId", a.studentId()).append("slotId", a.slotId()).append("subject", a.subject()).append("status", a.status().name()).append("blocking", a.status().blocksSlot()); }
    private static Appointment appointmentFrom(Document d) { return new Appointment(d.getString("_id"), d.getString("studentId"), d.getString("slotId"), d.getString("subject"), AppointmentStatus.valueOf(d.getString("status"))); }
    private static void seed(MongoCollection<Document> c, Document d) {
        try { c.updateOne(eq("_id", d.getString("_id")), new Document("$setOnInsert", d), new UpdateOptions().upsert(true)); }
        catch (MongoWriteException ex) { if (ex.getCode()!=11000) throw ex; }
    }
    public Optional<Tutor> tutor(String id) { return Optional.ofNullable(tutors.find(eq("_id", id)).first()).map(MongoStore::tutorFrom); }
    public List<Tutor> tutors() { return tutors.find().map(MongoStore::tutorFrom).into(new ArrayList<>()); }
    public void saveTutor(Tutor t) { tutors.replaceOne(eq("_id", t.id()), doc(t), new ReplaceOptions().upsert(true)); }
    public void seedTutor(Tutor t) { seed(tutors, doc(t)); }
    public Optional<Slot> slot(String id) { return Optional.ofNullable(slots.find(eq("_id", id)).first()).map(MongoStore::slotFrom); }
    public List<Slot> slots() { return slots.find().map(MongoStore::slotFrom).into(new ArrayList<>()); }
    public void seedSlot(Slot s) { seed(slots, new Document("_id",s.id()).append("tutorId",s.tutorId()).append("start",Date.from(s.start())).append("end",Date.from(s.end()))); }
    public Optional<Appointment> appointment(String id) { return Optional.ofNullable(appointments.find(eq("_id",id)).first()).map(MongoStore::appointmentFrom); }
    public List<Appointment> appointments() { return appointments.find().map(MongoStore::appointmentFrom).into(new ArrayList<>()); }
    public boolean insertIfFree(Appointment a) {
        try { appointments.insertOne(doc(a)); return true; }
        catch (MongoWriteException ex) { if (ex.getCode()==11000) return false; throw ex; }
    }
    public boolean replaceIfBooked(Appointment a) { return appointments.replaceOne(and(eq("_id",a.id()),eq("status","Booked")),doc(a)).getModifiedCount()==1; }
    public void close() { client.close(); }
}
