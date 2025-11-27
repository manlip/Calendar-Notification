package lt.ld.calendar.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.LocalTime;
import lt.ld.calendar.reminder.domain.Reminder;
import lt.ld.calendar.reminder.dto.ReminderRequest;
import lt.ld.calendar.reminder.dto.ReminderResponse;
import lt.ld.calendar.reminder.infrastructure.persistence.ReminderJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@SuppressWarnings("null")
class ReminderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
        private ReminderJpaRepository reminderRepository;

    @BeforeEach
    void clearRepository() {
        reminderRepository.deleteAll();
    }

    @Test
    void shouldReturnRemindersWithinOneYearFromBaseDate() throws Exception {
        LocalDate base = LocalDate.now();
        Reminder withinWindow = reminderRepository.save(
                Reminder.schedule(base.plusDays(1), LocalTime.of(9, 0), "Upcoming event"));
        reminderRepository.save(
                Reminder.schedule(base.plusYears(2), LocalTime.of(9, 0), "Outside window"));

        mockMvc.perform(get("/reminders").param("date", base.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(withinWindow.getId()));
    }

    @Test
    void shouldDefaultDateToCurrentDateWhenMissing() throws Exception {
        LocalDate today = LocalDate.now();
        Reminder kept = reminderRepository.save(
                Reminder.schedule(today.plusDays(3), LocalTime.NOON, "Kept"));
        reminderRepository.save(
                Reminder.schedule(today.plusYears(2), LocalTime.of(8, 0), "Filtered"));

        mockMvc.perform(get("/reminders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(kept.getId()));
    }

    @Test
    void shouldSortResultsWhenRequested() throws Exception {
        LocalDate today = LocalDate.now().plusDays(1);
        Reminder firstDate = reminderRepository.save(
                Reminder.schedule(today.plusDays(3), LocalTime.of(15, 0), "Late date"));
        Reminder secondDate = reminderRepository.save(
                Reminder.schedule(today.plusDays(1), LocalTime.of(9, 0), "Early date"));
        Reminder thirdDate = reminderRepository.save(
                Reminder.schedule(today.plusDays(2), LocalTime.of(6, 0), "Mid date"));

        mockMvc.perform(get("/reminders").param("sort", "date,time"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(secondDate.getId()))
                .andExpect(jsonPath("$.data[1].id").value(thirdDate.getId()))
                .andExpect(jsonPath("$.data[2].id").value(firstDate.getId()));

        mockMvc.perform(get("/reminders").param("sort", "time,id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(thirdDate.getId()))
                .andExpect(jsonPath("$.data[1].id").value(secondDate.getId()))
                .andExpect(jsonPath("$.data[2].id").value(firstDate.getId()));

        mockMvc.perform(get("/reminders").param("sort", "id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(firstDate.getId()))
                .andExpect(jsonPath("$.data[1].id").value(secondDate.getId()))
                .andExpect(jsonPath("$.data[2].id").value(thirdDate.getId()));
    }

    @Test
    void shouldCreateUpdateAndDeleteReminder() throws Exception {
        LocalDate createDate = LocalDate.now().plusDays(2);
        ReminderRequest createRequest = new ReminderRequest(createDate, LocalTime.of(14, 30), "Doctor");

        String createResponse = mockMvc.perform(post("/reminders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.note").value("Doctor"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        ReminderResponse created = objectMapper.treeToValue(
                objectMapper.readTree(createResponse).get("data"),
                ReminderResponse.class);
        ReminderRequest updateRequest = new ReminderRequest(
                createDate.plusDays(1), LocalTime.of(16, 0), "Updated note");

        mockMvc.perform(put("/reminders/{id}", created.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.date").value(createDate.plusDays(1).toString()))
                .andExpect(jsonPath("$.data.time").value("16:00:00"))
                .andExpect(jsonPath("$.data.note").value("Updated note"));

        mockMvc.perform(delete("/reminders/{id}", created.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Reminder deleted"));

        assertThat(reminderRepository.findById(created.id())).isEmpty();
    }

    @Test
    void shouldRejectPastDatesOnCreate() throws Exception {
        ReminderRequest invalidRequest = new ReminderRequest(
                LocalDate.now().minusDays(1), LocalTime.NOON, "Past");

        mockMvc.perform(post("/reminders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldRejectUnknownSortParameter() throws Exception {
        reminderRepository.save(
                Reminder.schedule(LocalDate.now().plusDays(1), LocalTime.NOON, "Any"));

        mockMvc.perform(get("/reminders").param("sort", "priority"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported sort parameter: priority"));
    }

    @Test
        @SuppressWarnings("null")
        void shouldRejectPastDatesOnUpdate() throws Exception {
        Long reminderId = reminderRepository.save(
                        Reminder.schedule(LocalDate.now().plusDays(5), LocalTime.MIDNIGHT, "Original"))
                .getId();

        ReminderRequest invalidUpdate = new ReminderRequest(
                LocalDate.now().minusDays(1), LocalTime.NOON, "Updated");

        mockMvc.perform(put("/reminders/{id}", reminderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
        @SuppressWarnings("null")
        void shouldRejectNullFieldsOnUpdate() throws Exception {
        Long reminderId = reminderRepository.save(
                        Reminder.schedule(LocalDate.now().plusDays(5), LocalTime.MIDNIGHT, "Original"))
                .getId();

        String payload = "{\"date\": \"" + LocalDate.now().plusDays(6) + "\"}"; // missing time & note

        mockMvc.perform(put("/reminders/{id}", reminderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
