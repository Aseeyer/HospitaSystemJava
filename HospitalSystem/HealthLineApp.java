import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

class Person {
    private int id;
    private String fullName;
    private String contactInformation;

    public Person(int id, String fullName, String contactInformation) {
        this.id = id;
        this.fullName = fullName;
        this.contactInformation = contactInformation;
    }

    public String getFullName() {
        return fullName;
    }

    public String getContactInformation() {
        return contactInformation;
    }

    public String getDetails() {
        return fullName + " (" + contactInformation + ")";
    }
}

class Doctor extends Person {
    private String department;
    private boolean available;

    public Doctor(int id, String fullName, String contactInformation, String department) {
        super(id, fullName, contactInformation);
        this.department = department;
        this.available = true;
    }

    public String getDepartment() {
        return department;
    }

    public void setAvailability(boolean available) {
        this.available = available;
    }

    public boolean isAvailable() {
        return available;
    }
}

class Patient extends Person {
    private int age;
    private String reasonForVisit;

    public Patient(int id, String fullName, String contactInformation, int age, String reasonForVisit) {
        super(id, fullName, contactInformation);
        this.age = age;
        this.reasonForVisit = reasonForVisit;
    }

    public int getAge() {
        return age;
    }

    public String getReasonForVisit() {
        return reasonForVisit;
    }

    public void updateReasonForVisit(String newReason) {
        this.reasonForVisit = newReason;
    }
}

class Appointment {
    private int appointmentId;
    private Doctor doctor;
    private Patient patient;
    private LocalDateTime appointmentDateTime;
    private String status;

    public Appointment(int appointmentId, Doctor doctor, Patient patient, LocalDateTime appointmentDateTime) {
        this.appointmentId = appointmentId;
        this.doctor = doctor;
        this.patient = patient;
        this.appointmentDateTime = appointmentDateTime;
        this.status = "scheduled";
    }

    public void schedule() {
        this.status = "scheduled";
    }

    public void cancel() {
        this.status = "cancelled";
    }

    public void reschedule(LocalDateTime newDateTime) {
        this.appointmentDateTime = newDateTime;
        this.status = "rescheduled";
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getAppointmentDateTime() {
        return appointmentDateTime;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public Patient getPatient() {
        return patient;
    }
}

class QueueManager {
    private Queue<Patient> waitingQueue = new LinkedList<>();

    public void addPatientToQueue(Patient patient) {
        waitingQueue.add(patient);
    }

    public Patient callNextPatient() {
        return waitingQueue.poll();
    }

    public void prioritizeEmergencyPatient(Patient patient) {
        LinkedList<Patient> temp = new LinkedList<>(waitingQueue);
        temp.addFirst(patient);
        waitingQueue = temp;
    }

    public int getQueueLength() {
        return waitingQueue.size();
    }
}

class HospitalSystem {
    private List<Doctor> doctors = new ArrayList<>();
    private List<Patient> patients = new ArrayList<>();
    private List<Appointment> appointments = new ArrayList<>();
    private QueueManager queueManager = new QueueManager();

    public void registerDoctor(Doctor doctor) {
        doctors.add(doctor);
    }

    public void registerPatient(Patient patient) {
        patients.add(patient);
    }

    public Appointment scheduleAppointment(Doctor doctor, Patient patient, LocalDateTime appointmentDateTime) {
        if (!doctor.isAvailable()) return null;
        for (Appointment existing : appointments) {
            if (existing.getDoctor().equals(doctor) && existing.getAppointmentDateTime().equals(appointmentDateTime)) {
                return null;
            }
        }
        Appointment appointment = new Appointment(appointments.size() + 1, doctor, patient, appointmentDateTime);
        appointments.add(appointment);
        return appointment;
    }

    public List<Doctor> viewAllDoctors() {
        return doctors;
    }

    public List<Appointment> viewAllAppointments() {
        return appointments;
    }

    public QueueManager getQueueManager() {
        return queueManager;
    }

    public int getTotalDoctors() {
        return doctors.size();
    }

    public int getTotalPatients() {
        return patients.size();
    }

    public int getTotalAppointments() {
        return appointments.size();
    }

    public int getQueueLength() {
        return queueManager.getQueueLength();
    }
}
