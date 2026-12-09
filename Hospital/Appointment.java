package Hospital;

import java.time.LocalDate;
import java.time.LocalTime;

public record Appointment(
        int id,
        Patient patient,
        Doctor doctor,
        LocalDate date,
        LocalTime time,
        double fee,
        Status status
) {

    public Appointment withStatus(Status newStatus) {
        return new Appointment(
                id, patient, doctor,
                date, time, fee, newStatus
        );
    }
}
