package ca.ufv.tutoring.infrastructure;
import ca.ufv.tutoring.repository.Store;
import ca.ufv.tutoring.application.SampleData;
import java.time.Clock;
// Factory Method: shared initialization, backend-specific creation.
public abstract class StoreFactory {
    protected abstract Store createStore();
    public final Store open(Clock clock) {
        Store store=createStore();
        try { SampleData.seed(store,clock); return store; }
        catch (RuntimeException ex) { store.close(); throw ex; }
    }
}
