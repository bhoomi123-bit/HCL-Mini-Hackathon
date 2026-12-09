package Hospital;




import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Predicate;

public class HospitalService {

    private final List<Appointment> appointments =
            new ArrayList<>();

    private final AtomicInteger appointmentCounter =
            new AtomicInteger(5001);

    // MODULE 1: Display all doctors

    public void displayDoctors() {

        Function<Doctor, String> formatter =
                d -> d.id() + " | " + d.name()
                        + " | " + d.specialization()
                        + " | Rs." + d.fee();

        System.out.println("\n========== DOCTOR LIST ==========");

        HospitalData.doctors.stream()
                .map(formatter)
                .forEach(System.out::println);
    }

    // Search doctor by specialization

    public void searchDoctorBySpecialization(String specialization) {

        List<Doctor> result = HospitalData.doctors.stream()
                .filter(d -> d.specialization()
                        .equalsIgnoreCase(specialization.strip()))
                .toList();

        if (result.isEmpty()) {
            System.out.println("No doctor found!");
        } else {
            result.forEach(System.out::println);
        }
    }

    // Search patient by ID

    public void searchPatientById(int id) {

        Optional<Patient> patient =
                Optional.ofNullable(HospitalData.patients.get(id));

        patient.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Patient not found!")
        );
    }

    // Filter doctors with fees above 600

    public void filterDoctorsByFee() {

        Predicate<Doctor> highFee =
                d -> d.fee() > 600;

        HospitalData.doctors.stream()
                .filter(highFee)
                .forEach(System.out::println);
    }

    // Sort doctors by consultation fee

    public void sortDoctorsByFee() {

        HospitalData.doctors.stream()
                .sorted(Comparator.comparingDouble(Doctor::fee))
                .forEach(System.out::println);
    }

    // Find doctor

    public Optional<Doctor> findDoctor(int id) {

        return HospitalData.doctors.stream()
                .filter(d -> d.id() == id)
                .findFirst();
    }

    // Find patient

    public Optional<Patient> findPatient(int id) {

        return Optional.ofNullable(
                HospitalData.patients.get(id)
        );
    }

    // MODULE 2: Book appointment

    public BookingResult bookAppointment(
            int patientId,
            int doctorId,
            LocalDate date,
            LocalTime time) {

        Optional<Patient> patient = findPatient(patientId);
        Optional<Doctor> doctor = findDoctor(doctorId);

        if (patient.isEmpty()) {
            return new BookingFailure("Invalid Patient ID!");
        }

        if (doctor.isEmpty()) {
            return new BookingFailure("Invalid Doctor ID!");
        }

        if (date.isBefore(LocalDate.now())) {
            return new BookingFailure(
                    "Cannot book an appointment in the past!"
            );
        }

        // Check duplicate booking

        boolean duplicate = appointments.stream()
                .anyMatch(a ->
                        a.doctor().id() == doctorId
                                && a.date().equals(date)
                                && a.time().equals(time)
                                && a.status() == Status.BOOKED
                );

        if (duplicate) {
            return new BookingFailure(
                    "Doctor already has an appointment at this date and time!"
            );
        }

        int appointmentId =
                appointmentCounter.getAndIncrement();

        Appointment appointment = new Appointment(
                appointmentId,
                patient.get(),
                doctor.get(),
                date,
                time,
                doctor.get().fee(),
                Status.BOOKED
        );

        appointments.add(appointment);

        return new BookingSuccess(appointment);
    }

    // Display appointment confirmation

    public void printAppointment(Appointment a) {

        System.out.println("\n========== APPOINTMENT DETAILS ==========");

        System.out.println("Appointment ID : " + a.id());
        System.out.println("Patient Name   : " + a.patient().name());
        System.out.println("Doctor Name    : " + a.doctor().name());
        System.out.println("Date           : " + a.date());
        System.out.println("Time           : " + a.time());
        System.out.println("Fee            : Rs." + a.fee());

        String statusMessage = switch (a.status()) {
            case BOOKED -> "BOOKED";
            case CANCELLED -> "CANCELLED";
        };

        System.out.println("Status         : " + statusMessage);
    }

    // Display all appointments

    public void displayAllAppointments() {

        if (appointments.isEmpty()) {
            System.out.println("No appointments available!");
            return;
        }

        appointments.forEach(this::printAppointment);
    }

    // Search appointment by ID

    public void searchAppointmentById(int id) {

        Optional<Appointment> result = appointments.stream()
                .filter(a -> a.id() == id)
                .findFirst();

        result.ifPresentOrElse(
                this::printAppointment,
                () -> System.out.println("Appointment not found!")
        );
    }

    // Cancel appointment

    public void cancelAppointment(int id) {

        for (int i = 0; i < appointments.size(); i++) {

            Appointment a = appointments.get(i);

            if (a.id() == id) {

                if (a.status() == Status.CANCELLED) {
                    System.out.println("Appointment already cancelled!");
                    return;
                }

                appointments.set(
                        i,
                        a.withStatus(Status.CANCELLED)
                );

                System.out.println("Appointment cancelled successfully!");
                return;
            }
        }

        System.out.println("Appointment not found!");
    }

    // Display today's appointments

    public void displayTodaysAppointments() {

        LocalDate today = LocalDate.now();

        List<Appointment> todayAppointments =
                appointments.stream()
                        .filter(a -> a.date().equals(today))
                        .filter(a -> a.status() == Status.BOOKED)
                        .toList();

        if (todayAppointments.isEmpty()) {
            System.out.println("No appointments scheduled today!");
        } else {
            todayAppointments.forEach(this::printAppointment);
        }
    }

    // Getter for analytics class

    public List<Appointment> getAppointments() {
        return appointments;
    }
}

