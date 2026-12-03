package ca.ufv.tutoring.repository;
public interface Store extends TutorRepository, SlotRepository, AppointmentRepository, AutoCloseable {
    @Override default void close() {}
}
