package Hospital;

import java.util.List;
import java.util.Map;

public class HospitalData {

    public static final List<Doctor> doctors = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    public static final Map<Integer, Patient> patients = Map.of(
            201, new Patient(201, "Rahul", 25),
            202, new Patient(202, "Priya", 30),
            203, new Patient(203, "Aman", 22),
            204, new Patient(204, "Sneha", 28),
            205, new Patient(205, "Karan", 35)
    );
}

