package Hospital;

import java.util.*;
import java.util.stream.Collectors;

public class HospitalAnalytics {

    private final HospitalService service;

    public HospitalAnalytics(HospitalService service) {
        this.service = service;
    }

    // Total appointments

    public long totalAppointments() {
        return service.getAppointments().size();
    }

    // Total booked appointments

    public long bookedAppointments() {
        return service.getAppointments().stream()
                .filter(a -> a.status() == Status.BOOKED)
                .count();
    }

    // Total cancelled appointments

    public long cancelledAppointments() {
        return service.getAppointments().stream()
                .filter(a -> a.status() == Status.CANCELLED)
                .count();
    }

    // Calculate revenue

    public double totalRevenue() {
        return service.getAppointments().stream()
                .filter(a -> a.status() == Status.BOOKED)
                .mapToDouble(Appointment::fee)
                .sum();
    }

    // Group appointments by doctor

    public Map<String, Long> doctorWiseAppointments() {

        return service.getAppointments().stream()
                .filter(a -> a.status() == Status.BOOKED)
                .collect(Collectors.groupingBy(
                        a -> a.doctor().name(),
                        Collectors.counting()
                ));
    }

    // Doctor with highest appointments

    public void highestAppointmentDoctor(
            Map<String, Long> doctorStats) {

        doctorStats.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresentOrElse(
                        entry -> System.out.println(
                                "Highest Appointments: "
                                        + entry.getKey()
                                        + " : " + entry.getValue()
                        ),
                        () -> System.out.println(
                                "No appointments available!"
                        )
                );
    }

    // Generate complete hospital report

    public void generateReport() {

        var doctorStats = doctorWiseAppointments();

        String report = """
                
                ====================================
                       HOSPITAL ANALYTICS REPORT
                ====================================
                Total Appointments  : %d
                Booked Appointments : %d
                Cancelled           : %d
                Total Revenue       : Rs.%.2f
                
                DOCTOR WISE APPOINTMENTS
                ====================================
                """.formatted(
                totalAppointments(),
                bookedAppointments(),
                cancelledAppointments(),
                totalRevenue()
        );

        System.out.println(report);

        HospitalData.doctors.forEach(d ->
                System.out.println(
                        d.name() + " : "
                                + doctorStats.getOrDefault(
                                d.name(), 0L
                        )
                )
        );

        System.out.println();

        highestAppointmentDoctor(doctorStats);

        System.out.println("\nReport Generated Successfully!");
    }
}

