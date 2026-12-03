package ca.ufv.tutoring.infrastructure;
import ca.ufv.tutoring.repository.Store;
public final class MemoryStoreFactory extends StoreFactory {
    @Override protected Store createStore() { return new MemoryStore(); }
}
