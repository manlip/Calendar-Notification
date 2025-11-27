package lt.ld.calendar.reminder.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lt.ld.calendar.reminder.domain.Reminder;
import lt.ld.calendar.reminder.domain.ReminderRepository;
import lt.ld.calendar.reminder.dto.ReminderRequest;
import lt.ld.calendar.reminder.dto.ReminderResponse;
import lt.ld.calendar.reminder.exception.ReminderNotFoundException;
import lt.ld.calendar.reminder.mapper.ReminderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReminderApplicationServiceTest {

    @Mock
    private ReminderRepository reminderRepository;

    @Mock
    private ReminderMapper reminderMapper;

    @InjectMocks
    private ReminderApplicationService service;

    @Captor
    private ArgumentCaptor<Reminder> reminderCaptor;

    @BeforeEach
    void setupMapper() {
        lenient().when(reminderMapper.toResponse(any())).thenAnswer(invocation -> {
            Reminder reminder = invocation.getArgument(0);
            return new ReminderResponse(
                    reminder.getId(),
                    reminder.getReminderDate(),
                    reminder.getReminderTime(),
                    reminder.getNote());
        });
    }

    @Test
    void getRemindersShouldSortAccordingToParams() throws Exception {
        LocalDate base = LocalDate.now();
        Reminder early = Reminder.schedule(base.plusDays(1), LocalTime.of(9, 0), "Early");
        setId(early, 2L);
        Reminder late = Reminder.schedule(base.plusDays(3), LocalTime.NOON, "Late");
        setId(late, 1L);
        when(reminderRepository.findByReminderDateBetween(eq(base), eq(base.plusYears(1))))
            .thenReturn(new ArrayList<>(List.of(late, early)));

        List<ReminderResponse> responses = service.getReminders(base, "date");

        assertThat(responses).extracting(ReminderResponse::date).containsExactly(
                early.getReminderDate(),
                late.getReminderDate());
    }

    @Test
    void getRemindersWithoutSortReturnsAsIs() {
        LocalDate base = LocalDate.now();
        Reminder reminder = Reminder.schedule(base.plusDays(2), LocalTime.NOON, "Note");
        when(reminderRepository.findByReminderDateBetween(eq(base), eq(base.plusYears(1))))
                .thenReturn(List.of(reminder));

        List<ReminderResponse> responses = service.getReminders(base, null);

        assertThat(responses).hasSize(1);
    }

    @Test
    void getRemindersPropagatesInvalidSort() {
        LocalDate base = LocalDate.now();

        assertThatThrownBy(() -> service.getReminders(base, "priority"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void createReminderShouldScheduleAndPersist() {
        LocalDate date = LocalDate.now().plusDays(2);
        Reminder saved = Reminder.schedule(date, LocalTime.NOON, "Doctor");
        when(reminderRepository.save(any())).thenReturn(saved);

        ReminderResponse response = service.createReminder(new ReminderRequest(date, LocalTime.NOON, "Doctor"));

        verify(reminderRepository).save(reminderCaptor.capture());
        Reminder persisted = reminderCaptor.getValue();
        assertThat(persisted.getReminderDate()).isEqualTo(date);
        assertThat(response.note()).isEqualTo("Doctor");
    }

    @Test
    void updateReminderShouldRescheduleAndSave() {
        LocalDate date = LocalDate.now().plusDays(2);
        Reminder existing = Reminder.schedule(date, LocalTime.NOON, "Initial");
        when(reminderRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(reminderRepository.save(existing)).thenReturn(existing);

        ReminderRequest updateRequest = new ReminderRequest(
                date.plusDays(2), LocalTime.of(18, 0), "Updated");

        ReminderResponse response = service.updateReminder(5L, updateRequest);

        assertThat(existing.getReminderDate()).isEqualTo(updateRequest.date());
        assertThat(existing.getReminderTime()).isEqualTo(updateRequest.time());
        assertThat(response.note()).isEqualTo("Updated");
    }

    @Test
    void updateReminderThrowsWhenNotFound() {
        when(reminderRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateReminder(9L,
                new ReminderRequest(LocalDate.now().plusDays(1), LocalTime.NOON, "Note")))
                .isInstanceOf(ReminderNotFoundException.class);
    }

    @Test
    void deleteReminderRemovesWhenPresent() {
        when(reminderRepository.existsById(3L)).thenReturn(true);

        service.deleteReminder(3L);

        verify(reminderRepository).deleteById(3L);
    }

    @Test
    void deleteReminderThrowsWhenMissing() {
        when(reminderRepository.existsById(4L)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteReminder(4L))
                .isInstanceOf(ReminderNotFoundException.class);
    }

    private void setId(Reminder reminder, long id) throws Exception {
        Field field = Reminder.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(reminder, id);
    }
}
