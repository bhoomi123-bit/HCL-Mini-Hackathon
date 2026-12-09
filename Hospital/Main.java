package Hospital;



import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);

    static HospitalService service = new HospitalService();

    static HospitalAnalytics analytics =
            new HospitalAnalytics(service);

    static AsyncReportService asyncService =
            new AsyncReportService(analytics);

    public static void main(String[] args) {

        boolean running = true;

        String menu = """
                
                =====================================
                   HOSPITAL APPOINTMENT MANAGEMENT
                =====================================
                1. Display All Doctors
                2. Search Doctor By Specialization
                3. Search Patient By ID
                4. Book Appointment
                5. Display All Appointments
                6. Search Appointment By ID
                7. Cancel Appointment
                8. Display Today's Appointments
                9. Generate Hospital Report
                10. Generate Async Report
                11. Exit
                =====================================
                Enter Your Choice:
                """;

        while (running) {

            System.out.println(menu);

            int choice = readInt();

            switch (choice) {

                case 1 -> service.displayDoctors();

                case 2 -> {
                    System.out.print("Enter Specialization: ");
                    String specialization = sc.nextLine().strip();

                    if (specialization.isBlank()) {
                        System.out.println("Specialization cannot be blank!");
                    } else {
                        service.searchDoctorBySpecialization(
                                specialization
                        );
                    }
                }

                case 3 -> {
                    System.out.print("Enter Patient ID: ");
                    int id = readInt();

                    service.searchPatientById(id);
                }

                case 4 -> bookAppointment();

                case 5 -> service.displayAllAppointments();

                case 6 -> {
                    System.out.print("Enter Appointment ID: ");
                    int id = readInt();

                    service.searchAppointmentById(id);
                }

                case 7 -> {
                    System.out.print("Enter Appointment ID: ");
                    int id = readInt();

                    service.cancelAppointment(id);
                }

                case 8 -> service.displayTodaysAppointments();

                case 9 -> analytics.generateReport();

                case 10 -> asyncService.generateAsyncReport();

                case 11 -> {
                    System.out.println(
                            "Thank you for using Hospital Management System!"
                    );
                    running = false;
                }

                default -> System.out.println(
                        "Invalid choice! Please try again."
                );
            }
        }

        sc.close();
    }

    // Appointment booking input

    static void bookAppointment() {

        System.out.println("\n========== BOOK APPOINTMENT ==========");

        System.out.print("Enter Patient ID: ");
        int patientId = readInt();

        System.out.print("Enter Doctor ID: ");
        int doctorId = readInt();

        try {

            System.out.print("Enter Date (yyyy-MM-dd): ");
            LocalDate date = LocalDate.parse(
                    sc.nextLine().strip()
            );

            System.out.print("Enter Time (HH:mm): ");
            LocalTime time = LocalTime.parse(
                    sc.nextLine().strip()
            );

            BookingResult result = service.bookAppointment(
                    patientId,
                    doctorId,
                    date,
                    time
            );

            if (result instanceof BookingSuccess success) {

                service.printAppointment(
                        success.appointment()
                );

                System.out.println(
                        "Appointment booked successfully!"
                );

            } else if (result instanceof BookingFailure failure) {

                System.out.println(
                        "Booking Failed: " + failure.message()
                );
            }

        } catch (DateTimeParseException e) {

            System.out.println(
                    "Invalid date/time format! Please use yyyy-MM-dd and HH:mm."
            );

        } catch (Exception e) {

            System.out.println(
                    "Something went wrong: " + e.getMessage()
            );
        }
    }

    // Safe integer input

    static int readInt() {

        while (true) {

            try {

                return Integer.parseInt(
                        sc.nextLine().strip()
                );

            } catch (NumberFormatException e) {

                System.out.print(
                        "Please enter a valid number: "
                );
            }
        }
    }
}

