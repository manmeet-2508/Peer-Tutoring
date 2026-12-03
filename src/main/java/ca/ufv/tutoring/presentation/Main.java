package ca.ufv.tutoring.presentation;
import ca.ufv.tutoring.application.TutoringService;
import ca.ufv.tutoring.infrastructure.*;
import ca.ufv.tutoring.repository.Store;
import java.time.Clock;
import java.util.Scanner;
public final class Main {
    public static void main(String[] args) {
        Clock clock=Clock.systemUTC();
        boolean memory=java.util.Arrays.asList(args).contains("--memory");
        StoreFactory factory=memory?new MemoryStoreFactory():new MongoStoreFactory(System.getenv().getOrDefault("MONGODB_URI","mongodb://localhost:27017"),System.getenv().getOrDefault("MONGODB_DATABASE","peer_tutoring"));
        try (Store store=factory.open(clock); Scanner input=new Scanner(System.in)) {
            if (java.util.Arrays.asList(args).contains("--demo-outcome")) ca.ufv.tutoring.application.SampleData.seedOutcomeDemo(store,clock);
            System.out.println(memory?"In-memory mode (not persistent)":"MongoDB persistence enabled");
            new ConsoleUI(new TutoringService(store,store,store,clock),input).run();
        }
    }
}
