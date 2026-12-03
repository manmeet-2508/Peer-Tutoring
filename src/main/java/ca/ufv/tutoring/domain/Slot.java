package ca.ufv.tutoring.domain;
import java.time.Instant;
public record Slot(String id, String tutorId, Instant start, Instant end) {
    public Slot { if (!end.isAfter(start)) throw new IllegalArgumentException("Invalid slot duration"); }
}
