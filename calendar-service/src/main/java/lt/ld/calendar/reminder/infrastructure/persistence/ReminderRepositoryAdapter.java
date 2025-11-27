package lt.ld.calendar.reminder.infrastructure.persistence;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lt.ld.calendar.reminder.domain.Reminder;
import lt.ld.calendar.reminder.domain.ReminderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ReminderRepositoryAdapter implements ReminderRepository {

    private final ReminderJpaRepository reminderJpaRepository;

    @Override
    public List<Reminder> findByReminderDateBetween(LocalDate start, LocalDate end) {
        return reminderJpaRepository.findByReminderDateBetween(start, end);
    }

    @Override
    public Optional<Reminder> findById(Long id) {
        return reminderJpaRepository.findById(id);
    }

    @Override
    public Reminder save(Reminder reminder) {
        return reminderJpaRepository.save(reminder);
    }

    @Override
    public boolean existsById(Long id) {
        return reminderJpaRepository.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        reminderJpaRepository.deleteById(id);
    }
}
