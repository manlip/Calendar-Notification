package lt.ld.calendar.reminder.infrastructure.persistence;

import java.time.LocalDate;
import java.util.List;
import lt.ld.calendar.reminder.domain.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReminderJpaRepository extends JpaRepository<Reminder, Long> {

    List<Reminder> findByReminderDateBetween(LocalDate start, LocalDate end);
}
