package lt.ld.calendar.reminder.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import lt.ld.calendar.reminder.domain.Reminder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReminderRepositoryAdapterTest {

    @Mock
    private ReminderJpaRepository jpaRepository;

    @InjectMocks
    private ReminderRepositoryAdapter adapter;

    private Reminder reminder;

    @BeforeEach
    void setUp() {
        reminder = Reminder.schedule(LocalDate.now().plusDays(1), LocalTime.NOON, "Call client");
    }

    @Test
    void findByReminderDateBetweenDelegatesToJpaRepository() {
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(10);
        when(jpaRepository.findByReminderDateBetween(start, end)).thenReturn(List.of(reminder));

        assertThat(adapter.findByReminderDateBetween(start, end)).containsExactly(reminder);
        verify(jpaRepository).findByReminderDateBetween(start, end);
    }

    @Test
    void findByIdDelegatesToJpaRepository() {
        when(jpaRepository.findById(1L)).thenReturn(Optional.of(reminder));

        assertThat(adapter.findById(1L)).containsSame(reminder);
    }

    @Test
    void saveDelegatesToJpaRepository() {
        when(jpaRepository.save(reminder)).thenReturn(reminder);

        assertThat(adapter.save(reminder)).isSameAs(reminder);
    }

    @Test
    void existsByIdDelegatesToJpaRepository() {
        when(jpaRepository.existsById(2L)).thenReturn(true);

        assertThat(adapter.existsById(2L)).isTrue();
    }

    @Test
    void deleteByIdDelegatesToJpaRepository() {
        adapter.deleteById(3L);

        verify(jpaRepository).deleteById(3L);
    }
}
