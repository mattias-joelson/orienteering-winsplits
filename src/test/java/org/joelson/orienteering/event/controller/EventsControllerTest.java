package org.joelson.orienteering.event.controller;

import static org.hamcrest.Matchers.contains;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.event.dto.Event;
import org.joelson.orienteering.event.service.EventService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EventsController.class)
class EventsControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private EventService eventService;

  @Test
  void getEventsReturnsOkAndJsonList() throws Exception {
    List<Event> events =
        List.of(
            new Event(100, LocalDate.of(2026, 10, 10), "25-manna", List.of("Snättringe OK")),
            new Event(200, LocalDate.of(2026, 5, 2), "Tiomila", List.of("Vadstena OK")));
    when(eventService.getEvents()).thenReturn(events);

    mockMvc
        .perform(get("/v1/events").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].id").value(100))
        .andExpect(jsonPath("$[0].date").value("2026-10-10"))
        .andExpect(jsonPath("$[0].name").value("25-manna"))
        .andExpect(jsonPath("$[0].organizer", contains("Snättringe OK")))
        .andExpect(jsonPath("$[1].id").value(200))
        .andExpect(jsonPath("$[1].name").value("Tiomila"))
        .andExpect(jsonPath("$[1].organizer", contains("Vadstena OK")));

    verify(eventService).getEvents();
  }

  @Test
  void getEventReturnsOkAndJsonObject() throws Exception {
    int eventId = 117131;
    Event event =
        new Event(
            eventId,
            LocalDate.of(2026, 12, 12),
            "LiU Indoor, etapp 2",
            List.of("Linköpings OK", "LiTHe Vilse"));
    when(eventService.getEvent(eventId)).thenReturn(event);

    mockMvc
        .perform(get("/v1/events/{eventId}", eventId).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id").value(eventId))
        .andExpect(jsonPath("$.date").value("2026-12-12"))
        .andExpect(jsonPath("$.name").value("LiU Indoor, etapp 2"))
        .andExpect(jsonPath("$.organizer", contains("Linköpings OK", "LiTHe Vilse")));

    verify(eventService).getEvent(eventId);
  }

  @Test
  void getEventReturnsNotFoundWhenEventMissing() throws Exception {
    int eventId = 999999;
    when(eventService.getEvent(eventId))
        .thenThrow(new ElementNotFoundException("Event not found.", Map.of("eventId", eventId)));

    mockMvc
        .perform(get("/v1/events/{eventId}", eventId).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());

    verify(eventService).getEvent(eventId);
  }

  @Test
  void getEventWithInvalidPathVariableReturnsBadRequest() throws Exception {
    mockMvc
        .perform(get("/v1/events/notANumber").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());
  }
}
