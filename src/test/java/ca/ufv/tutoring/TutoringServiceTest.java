package ca.ufv.tutoring;
import org.junit.jupiter.api.Test;
class TutoringServiceTest {
 @Test void search(){BehaviourChecks.search();}
 @Test void book(){BehaviourChecks.book();}
 @Test void occupied(){BehaviourChecks.occupied();}
 @Test void cancelAndRebook(){BehaviourChecks.cancelAndRebook();}
 @Test void ownershipAndDeadline(){BehaviourChecks.ownershipAndDeadline();}
 @Test void inactiveAndUpdate(){BehaviourChecks.inactiveAndUpdate();}
 @Test void outcomes(){BehaviourChecks.outcomes();}
 @Test void concurrent() throws Exception{BehaviourChecks.concurrent();}
 @Test void seed(){BehaviourChecks.seed();}
}
