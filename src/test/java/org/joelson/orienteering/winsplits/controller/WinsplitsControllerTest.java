package org.joelson.orienteering.winsplits.controller;

import static org.hamcrest.Matchers.contains;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import org.joelson.orienteering.winsplits.dto.ClassDTO;
import org.joelson.orienteering.winsplits.dto.EventDTO;
import org.joelson.orienteering.winsplits.service.WinsplitsClassesService;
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

  @MockitoBean private WinsplitsClassesService classesService;

  @Test
  void getEventsReturnsOkAndJsonList() throws Exception {
    EventDTO event1 =
        new EventDTO(LocalDate.of(2026, 10, 10), 100, "25-manna", List.of("Snättringe OK"), 25);
    EventDTO event2 =
        new EventDTO(LocalDate.of(2026, 5, 2), 200, "Tiomila", List.of("Vadstena OK"), 10);

    when(eventsService.getEvents()).thenReturn(List.of(event1, event2));

    mockMvc
        .perform(get("/winsplits/events").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].date").value("2026-10-10"))
        .andExpect(jsonPath("$[0].databaseId").value(event1.databaseId()))
        .andExpect(jsonPath("$[0].name").value(event1.name()))
        .andExpect(jsonPath("$[0].organizer", contains("Snättringe OK")))
        .andExpect(jsonPath("$[0].classes").value(event1.classes()))
        .andExpect(jsonPath("$[1].date").value("2026-05-02"))
        .andExpect(jsonPath("$[1].databaseId").value(event2.databaseId()))
        .andExpect(jsonPath("$[1].name").value(event2.name()))
        .andExpect(jsonPath("$[1].organizer", contains(event2.organizer().getFirst())))
        .andExpect(jsonPath("$[1].classes").value(event2.classes()));

    verify(eventsService).getEvents();
  }

  @Test
  void getClassesReturnsOkAndJsonList() throws Exception {
    ClassDTO class1 = new ClassDTO(117096, 2, "Superion dam", 2, 22);
    ClassDTO class2 = new ClassDTO(117096, 1, "Superion herr", 30, 22);

    when(classesService.getClasses(117096)).thenReturn(List.of(class1, class2));

    mockMvc
        .perform(get("/winsplits/events/117096").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].databaseId").value(class1.databaseId()))
        .andExpect(jsonPath("$[0].categoryId").value(class1.categoryId()))
        .andExpect(jsonPath("$[0].name").value(class1.name()))
        .andExpect(jsonPath("$[0].runners").value(class1.runners()))
        .andExpect(jsonPath("$[0].controls").value(class1.controls()))
        .andExpect(jsonPath("$[1].databaseId").value(class2.databaseId()))
        .andExpect(jsonPath("$[1].categoryId").value(class2.categoryId()))
        .andExpect(jsonPath("$[1].name").value(class2.name()))
        .andExpect(jsonPath("$[1].runners").value(class2.runners()))
        .andExpect(jsonPath("$[1].controls").value(class2.controls()));

    verify(classesService).getClasses(117096);
  }

  @Test
  void getClassesWithInvalidPathVariableReturnsBadRequest() throws Exception {
    mockMvc
        .perform(get("/winsplits/events/notANumber").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());
  }
}
