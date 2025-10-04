import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class HealthLineAppTest {

    private HospitalSystem hospitalSystem;
    private Doctor doctor1;
    private Doctor doctor2;
    private Patient patient1;
    private Patient patient2;

    @BeforeEach
    void setUp() {
        hospitalSystem = new HospitalSystem();
        doctor1 = new Doctor(1, "Dr. Michael Smith", "09012345678", "Cardiology");
        doctor2 = new Doctor(2, "Dr. Jane Doe", "08098765432", "Neurology");
        patient1 = new Patient(1, "John Doe", "09011112222", 35, "Headache");
        patient2 = new Patient(2, "Mary Johnson", "07033334444", 42, "Chest pain");
    }

    @Test
    void testThatPersonDetailsAreReturnedCorrectly() {
        Person person = new Person(1, "John Doe", "09012345678");
        assertEquals("John Doe (09012345678)", person.getDetails());
    }

    @Test
    void testThatDoctorCanSetAndCheckAvailability() {
        doctor1.setAvailability(false);
        assertFalse(doctor1.isAvailable());
        doctor1.setAvailability(true);
        assertTrue(doctor1.isAvailable());
    }

    @Test
    void testThatPatientCanUpdateReasonForVisit() {
        patient1.updateReasonForVisit("Fever");
        assertEquals("Fever", patient1.getReasonForVisit());
    }

    @Test
    void testThatAppointmentCanBeScheduledAndHaveCorrectStatus() {
        LocalDateTime time = LocalDateTime.now();
        Appointment appointment = new Appointment(1, doctor1, patient1, time);
        appointment.schedule();
        assertEquals("scheduled", appointment.getStatus());
    }

    @Test
    void testThatAppointmentCanBeCancelled() {
        Appointment appointment = new Appointment(1, doctor1, patient1, LocalDateTime.now());
        appointment.cancel();
        assertEquals("cancelled", appointment.getStatus());
    }

    @Test
    void testThatAppointmentCanBeRescheduled() {
        Appointment appointment = new Appointment(1, doctor1, patient1, LocalDateTime.now());
        LocalDateTime newTime = LocalDateTime.now().plusDays(1);
        appointment.reschedule(newTime);
        assertEquals("rescheduled", appointment.getStatus());
        assertEquals(newTime, appointment.getAppointmentDateTime());
    }

    @Test
    void testThatPatientCanBeAddedAndCalledFromQueue() {
        QueueManager queue = new QueueManager();
        queue.addPatientToQueue(patient1);
        queue.addPatientToQueue(patient2);
        Patient next = queue.callNextPatient();
        assertEquals("John Doe", next.getFullName());
        assertEquals(1, queue.getQueueLength());
    }

    @Test
    void testThatEmergencyPatientIsPrioritized() {
        QueueManager queue = new QueueManager();
        queue.addPatientToQueue(patient1);
        queue.prioritizeEmergencyPatient(patient2);
        Patient next = queue.callNextPatient();
        assertEquals("Mary Johnson", next.getFullName());
    }

    @Test
    void testThatDoctorAndPatientCanBeRegistered() {
        hospitalSystem.registerDoctor(doctor1);
        hospitalSystem.registerPatient(patient1);
        assertEquals(1, hospitalSystem.getTotalDoctors());
        assertEquals(1, hospitalSystem.getTotalPatients());
    }

    @Test
    void testThatAppointmentCanBeScheduledForAvailableDoctor() {
        hospitalSystem.registerDoctor(doctor1);
        hospitalSystem.registerPatient(patient1);
        Appointment appointment = hospitalSystem.scheduleAppointment(doctor1, patient1, LocalDateTime.now());
        assertNotNull(appointment);
        assertEquals(1, hospitalSystem.getTotalAppointments());
    }

    @Test
    void testThatAppointmentCannotBeScheduledIfDoctorUnavailable() {
        doctor1.setAvailability(false);
        Appointment appointment = hospitalSystem.scheduleAppointment(doctor1, patient1, LocalDateTime.now());
        assertNull(appointment);
    }

    @Test
    void testThatDuplicateAppointmentCannotBeScheduledForSameDoctorAndTime() {
        hospitalSystem.registerDoctor(doctor1);
        hospitalSystem.registerPatient(patient1);
        LocalDateTime time = LocalDateTime.now();
        hospitalSystem.scheduleAppointment(doctor1, patient1, time);
        Appointment duplicate = hospitalSystem.scheduleAppointment(doctor1, patient2, time);
        assertNull(duplicate);
    }

    @Test
    void testThatHospitalInsightsAreCorrectlyGenerated() {
        hospitalSystem.registerDoctor(doctor1);
        hospitalSystem.registerPatient(patient1);
        hospitalSystem.getQueueManager().addPatientToQueue(patient1);
        hospitalSystem.scheduleAppointment(doctor1, patient1, LocalDateTime.now());
        assertEquals(1, hospitalSystem.getTotalDoctors());
        assertEquals(1, hospitalSystem.getTotalPatients());
        assertEquals(1, hospitalSystem.getTotalAppointments());
        assertEquals(1, hospitalSystem.getQueueLength());
    }
}
