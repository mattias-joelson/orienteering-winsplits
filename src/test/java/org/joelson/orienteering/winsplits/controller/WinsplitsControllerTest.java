package org.joelson.orienteering.winsplits.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import org.joelson.orienteering.winsplits.dto.EventDTO;
import org.joelson.orienteering.winsplits.service.WinsplitsEventsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(WinsplitsController.class)
class WinsplitsControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private WinsplitsEventsService eventsService;

  @Test
  void getEventsReturnsOkAndJsonList() throws Exception {
    EventDTO event1 =
        new EventDTO(LocalDate.of(2026, 10, 10), 100, "25-manna", "Snättringe OK", 25);
    EventDTO event2 = new EventDTO(LocalDate.of(2026, 5, 2), 200, "Tiomila", "Vadstena OK", 10);

    when(eventsService.getEvents()).thenReturn(List.of(event1, event2));

    mockMvc
        .perform(get("/winsplits/events").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].date").value("2026-10-10"))
        .andExpect(jsonPath("$[0].databaseId").value(event1.databaseId()))
        .andExpect(jsonPath("$[0].name").value(event1.name()))
        .andExpect(jsonPath("$[0].organizer").value(event1.organizer()))
        .andExpect(jsonPath("$[0].classes").value(event1.classes()))
        .andExpect(jsonPath("$[1].date").value("2026-05-02"))
        .andExpect(jsonPath("$[1].databaseId").value(event2.databaseId()))
        .andExpect(jsonPath("$[1].name").value(event2.name()))
        .andExpect(jsonPath("$[1].organizer").value(event2.organizer()))
        .andExpect(jsonPath("$[1].classes").value(event2.classes()));

    verify(eventsService).getEvents();
  }
}
