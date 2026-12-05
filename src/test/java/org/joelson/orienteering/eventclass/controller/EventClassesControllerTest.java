package org.joelson.orienteering.eventclass.controller;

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
import org.joelson.orienteering.eventclass.dto.EventClass;
import org.joelson.orienteering.eventclass.dto.EventClassResponse;
import org.joelson.orienteering.eventclass.service.EventClassService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EventClassesController.class)
class EventClassesControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private EventClassService eventClassService;

  @Test
  void getEventClassesReturnsOkAndJson() throws Exception {
    int eventId = 116786;
    Event event =
        new Event(
            eventId, LocalDate.of(2026, 11, 21), "TMOK Indoor", List.of("Tumba-Mälarhöjden OK"));
    EventClassResponse response =
        new EventClassResponse(event, List.of(new EventClass(1, "H21"), new EventClass(9, "D21")));

    when(eventClassService.getEventClasses(eventId)).thenReturn(response);

    mockMvc
        .perform(get("/v1/event-classes/{eventId}", eventId).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.event.id").value(eventId))
        .andExpect(jsonPath("$.event.name").value("TMOK Indoor"))
        .andExpect(jsonPath("$.event.organizer", contains("Tumba-Mälarhöjden OK")))
        .andExpect(jsonPath("$.eventClasses.length()").value(2))
        .andExpect(jsonPath("$.eventClasses[0].classId").value(1))
        .andExpect(jsonPath("$.eventClasses[0].name").value("H21"))
        .andExpect(jsonPath("$.eventClasses[1].classId").value(9))
        .andExpect(jsonPath("$.eventClasses[1].name").value("D21"));

    verify(eventClassService).getEventClasses(eventId);
  }

  @Test
  void getEventClassReturnsOkAndJson() throws Exception {
    int eventId = 116786;
    int classId = 9;
    Event event =
        new Event(
            eventId, LocalDate.of(2026, 11, 21), "TMOK Indoor", List.of("Tumba-Mälarhöjden OK"));
    EventClassResponse response =
        new EventClassResponse(event, List.of(new EventClass(classId, "D21")));

    when(eventClassService.getEventClass(eventId, classId)).thenReturn(response);

    mockMvc
        .perform(
            get("/v1/event-classes/{eventId}/{classId}", eventId, classId)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.event.id").value(eventId))
        .andExpect(jsonPath("$.eventClasses.length()").value(1))
        .andExpect(jsonPath("$.eventClasses[0].classId").value(classId))
        .andExpect(jsonPath("$.eventClasses[0].name").value("D21"));

    verify(eventClassService).getEventClass(eventId, classId);
  }

  @Test
  void getEventClassReturnsNotFoundWhenMissing() throws Exception {
    when(eventClassService.getEventClass(116786, 999))
        .thenThrow(new ElementNotFoundException("Event class not found.", Map.of("classId", 999)));

    mockMvc
        .perform(get("/v1/event-classes/116786/999").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
  }

  @Test
  void getEventClassWithInvalidPathVariableReturnsBadRequest() throws Exception {
    mockMvc
        .perform(get("/v1/event-classes/116786/abc").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());
  }
}
