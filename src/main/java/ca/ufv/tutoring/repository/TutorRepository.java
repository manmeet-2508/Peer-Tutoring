package ca.ufv.tutoring.repository;
import ca.ufv.tutoring.domain.Tutor;
import java.util.*;
public interface TutorRepository {
    Optional<Tutor> tutor(String id);
    List<Tutor> tutors();
    void saveTutor(Tutor tutor);
    void seedTutor(Tutor tutor);
}
