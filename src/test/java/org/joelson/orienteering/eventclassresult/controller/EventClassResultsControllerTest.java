package org.joelson.orienteering.eventclassresult.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.event.dto.Event;
import org.joelson.orienteering.eventclass.dto.EventClass;
import org.joelson.orienteering.eventclassleg.dto.EventClassLeg;
import org.joelson.orienteering.eventclassparticipantlegresult.dto.EventClassParticipantLegResult;
import org.joelson.orienteering.eventclassparticipantresult.dto.EventClassParticipantResult;
import org.joelson.orienteering.eventclassresult.dto.EventClassResultResponse;
import org.joelson.orienteering.eventclassresult.service.EventClassResultService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EventClassResultsController.class)
class EventClassResultsControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private EventClassResultService eventClassResultService;

  @Test
  void getEventClassResultReturnsOkAndJson() throws Exception {
    int eventId = 116786;
    int classId = 9;
    Event event =
        new Event(
            eventId, LocalDate.of(2026, 11, 21), "TMOK Indoor", List.of("Tumba-Mälarhöjden OK"));
    EventClass eventClass = new EventClass(classId, "D21");
    List<EventClassLeg> legs = List.of(new EventClassLeg(0, 0, 44));
    List<EventClassParticipantResult> participantResults =
        List.of(
            new EventClassParticipantResult(
                1,
                "Maria Gyllenspov",
                10,
                "Linköpings OK",
                "OK",
                1,
                LocalTime.of(10, 54, 0),
                451,
                0,
                null,
                List.of(
                    new EventClassParticipantLegResult(
                        0, false, 16, null, 2, 1, false, 16, 2, 1))));
    EventClassResultResponse response =
        new EventClassResultResponse(event, eventClass, legs, participantResults);

    when(eventClassResultService.getEventClassResult(eventId, classId)).thenReturn(response);

    mockMvc
        .perform(
            get("/v1/event-class-results/{eventId}/{classId}", eventId, classId)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.event.id").value(eventId))
        .andExpect(jsonPath("$.eventClass.classId").value(classId))
        .andExpect(jsonPath("$.legs.length()").value(1))
        .andExpect(jsonPath("$.participantResults.length()").value(1))
        .andExpect(jsonPath("$.participantResults[0].name").value("Maria Gyllenspov"))
        .andExpect(jsonPath("$.participantResults[0].status").value("OK"))
        .andExpect(jsonPath("$.participantResults[0].totalDuration").value(451));

    verify(eventClassResultService).getEventClassResult(eventId, classId);
  }

  @Test
  void getEventClassResultReturnsNotFoundWhenMissing() throws Exception {
    when(eventClassResultService.getEventClassResult(116786, 999))
        .thenThrow(new ElementNotFoundException("Not found.", Map.of("classId", 999)));

    mockMvc
        .perform(get("/v1/event-class-results/116786/999").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
  }

  @Test
  void getEventClassResultWithInvalidPathVariableReturnsBadRequest() throws Exception {
    mockMvc
        .perform(get("/v1/event-class-results/116786/abc").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());
  }
}
