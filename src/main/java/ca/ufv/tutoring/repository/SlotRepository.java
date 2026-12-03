package ca.ufv.tutoring.repository;
import ca.ufv.tutoring.domain.Slot;
import java.util.*;
public interface SlotRepository {
    Optional<Slot> slot(String id);
    List<Slot> slots();
    void seedSlot(Slot slot);
}
