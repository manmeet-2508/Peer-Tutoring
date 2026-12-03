package ca.ufv.tutoring.infrastructure;
import ca.ufv.tutoring.repository.Store;
public final class MongoStoreFactory extends StoreFactory {
    private final String uri, database;
    public MongoStoreFactory(String uri,String database) { this.uri=uri; this.database=database; }
    @Override protected Store createStore() { return new MongoStore(uri,database); }
}
