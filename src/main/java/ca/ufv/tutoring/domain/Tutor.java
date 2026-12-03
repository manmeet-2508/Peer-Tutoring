package ca.ufv.tutoring.domain;
import java.util.Set;
public record Tutor(String id, String name, Set<String> subjects, boolean active) {
    public Tutor { subjects = Set.copyOf(subjects); }
}
