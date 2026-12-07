package restoran.model;

import java.time.LocalDate;

public interface Reschedulable {
    void reschedule(LocalDate tanggalBaru, int idSesiBaru, int idMejaBaru);
}
