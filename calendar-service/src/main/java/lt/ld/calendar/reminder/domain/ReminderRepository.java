package lt.ld.calendar.reminder.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReminderRepository {

    List<Reminder> findByReminderDateBetween(LocalDate start, LocalDate end);

    Optional<Reminder> findById(Long id);

    Reminder save(Reminder reminder);

    boolean existsById(Long id);

    void deleteById(Long id);
}
