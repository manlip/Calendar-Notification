package lt.ld.calendar.reminder.application;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import lt.ld.calendar.reminder.domain.Reminder;
import lt.ld.calendar.reminder.domain.ReminderRepository;
import lt.ld.calendar.reminder.dto.ReminderRequest;
import lt.ld.calendar.reminder.dto.ReminderResponse;
import lt.ld.calendar.reminder.exception.ReminderNotFoundException;
import lt.ld.calendar.reminder.mapper.ReminderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReminderApplicationService {

    private final ReminderRepository reminderRepository;
    private final ReminderMapper reminderMapper;

    public List<ReminderResponse> getReminders(LocalDate baseDate, String sortParam) {
        LocalDate start = resolveStartDate(baseDate);
        LocalDate end = start.plusYears(1);
        List<Reminder> reminders = reminderRepository.findByReminderDateBetween(start, end);
        List<ReminderSortOption> sortOptions = ReminderSortOption.fromParams(sortParam);
        sort(reminders, sortOptions);
        return reminders.stream()
                .map(reminderMapper::toResponse)
                .toList();
    }

    @Transactional
    public ReminderResponse createReminder(ReminderRequest request) {
        Reminder reminder = Reminder.schedule(request.date(), request.time(), request.note());
        Reminder saved = reminderRepository.save(reminder);
        return reminderMapper.toResponse(saved);
    }

    @Transactional
    public ReminderResponse updateReminder(Long id, ReminderRequest request) {
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new ReminderNotFoundException(id));
        reminder.reschedule(request.date(), request.time(), request.note());
        Reminder updated = reminderRepository.save(reminder);
        return reminderMapper.toResponse(updated);
    }

    @Transactional
    public void deleteReminder(Long id) {
        if (!reminderRepository.existsById(id)) {
            throw new ReminderNotFoundException(id);
        }
        reminderRepository.deleteById(id);
    }

    private void sort(List<Reminder> reminders, List<ReminderSortOption> sortOptions) {
        if (sortOptions == null || sortOptions.isEmpty()) {
            return;
        }
        Comparator<Reminder> comparator = null;
        for (ReminderSortOption option : sortOptions) {
            comparator = comparator == null
                    ? option.comparator()
                    : comparator.thenComparing(option.comparator());
        }
        if (comparator != null) {
            reminders.sort(comparator);
        }
    }

    private LocalDate resolveStartDate(LocalDate suppliedDate) {
        return suppliedDate != null ? suppliedDate : LocalDate.now();
    }
}
