package org.joelson.orienteering.winsplits.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.joelson.orienteering.winsplits.dto.ClassDTO;
import org.joelson.orienteering.winsplits.dto.EventDTO;
import org.joelson.orienteering.winsplits.dto.LegDTO;
import org.joelson.orienteering.winsplits.dto.LegResultDTO;
import org.joelson.orienteering.winsplits.dto.ParticipantDTO;
import org.joelson.orienteering.winsplits.dto.TableDTO;
import org.joelson.orienteering.winsplits.service.WinsplitsClassesService;
import org.joelson.orienteering.winsplits.service.WinsplitsEventsService;
import org.joelson.orienteering.winsplits.service.WinsplitsTableService;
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

  @MockitoBean private WinsplitsTableService tableService;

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

  @Test
  void getTableReturnsOkAndJson() throws Exception {
    int databaseId = 116786;
    int categoryId = 9;
    List<LegDTO> mockLegs =
        List.of(
            new LegDTO(0, 44),
            new LegDTO(44, 36),
            new LegDTO(36, 46),
            new LegDTO(46, 41),
            new LegDTO(41, 37),
            new LegDTO(37, 0));
    List<ParticipantDTO> mockParticipants =
        List.of(
            new ParticipantDTO(
                "Maria Gyllenspov",
                "Onsala OK",
                1,
                LocalTime.of(10, 54, 0),
                "7.31",
                List.of(
                    new LegResultDTO(false, 16, null, 2, 1, false, 16, 2, 1),
                    new LegResultDTO(false, 14, null, 1, 0, false, 30, 1, -2),
                    new LegResultDTO(false, 51, null, 1, -4, false, 81, 1, -16),
                    new LegResultDTO(false, 287, null, 3, 19, false, 368, 1, -2),
                    new LegResultDTO(false, 17, null, 1, 0, false, 385, 1, -8),
                    new LegResultDTO(false, 66, null, 13, 29, false, 451, 1, -26))),
            new ParticipantDTO(
                "Tara Melander",
                "Dommarnas OK",
                null,
                LocalTime.of(11, 10, 0),
                "felst",
                List.of(
                    new LegResultDTO(false, 22, null, 13, 7, false, 22, 13, 7),
                    new LegResultDTO(false, 20, null, 22, 6, false, 42, 15, 12),
                    new LegResultDTO(false, 472, 370, 51, 421, false, 514, 50, 433),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, 1318, null, null),
                    new LegResultDTO(false, 129, 39, 37, 92, false, 1447, null, null))),
            new ParticipantDTO(
                "Lucia Maria Stolt",
                "OK Skogshjortarna",
                null,
                LocalTime.of(11, 22, 0),
                "utgått",
                List.of(
                    new LegResultDTO(false, 81, null, 51, 66, false, 81, 51, 61),
                    new LegResultDTO(false, 27, null, 39, 13, false, 108, 50, 78),
                    new LegResultDTO(false, 275, null, 49, 224, false, 383, 49, 302),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, 1968, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null))),
            new ParticipantDTO(
                "Kia Ylvander",
                "Markus OK",
                null,
                LocalTime.of(11, 32, 0),
                "diskv",
                List.of(
                    new LegResultDTO(false, 40, null, 44, 25, false, 40, 44, 25),
                    new LegResultDTO(false, 37, null, 47, 23, false, 77, 44, 47),
                    new LegResultDTO(false, 461, 346, 50, 410, false, 538, 51, 457),
                    new LegResultDTO(false, 917, null, 38, 649, false, 1455, 44, 1087),
                    new LegResultDTO(false, 30, null, 39, 13, false, 1485, 44, 1100),
                    new LegResultDTO(false, 102, null, 29, 65, false, 1587, 40, 1136))));
    TableDTO mockTable = new TableDTO(mockLegs, mockParticipants);

    when(tableService.getTable(databaseId, categoryId)).thenReturn(mockTable);

    mockMvc
        .perform(
            get("/winsplits/events/{databaseId}/{categoryId}", databaseId, categoryId)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.legs.length()").value(6))
        .andExpect(jsonPath("$.legs[0].fromControl").value(0))
        .andExpect(jsonPath("$.legs[0].toControl").value(44))
        .andExpect(jsonPath("$.participants.length()").value(4))
        // Verifiera godkänd löpare (Maria Gyllenspov)
        .andExpect(jsonPath("$.participants[0].name").value("Maria Gyllenspov"))
        .andExpect(jsonPath("$.participants[0].club").value("Onsala OK"))
        .andExpect(jsonPath("$.participants[0].position").value(1))
        .andExpect(jsonPath("$.participants[0].startTime").value("10:54:00"))
        .andExpect(jsonPath("$.participants[0].finishTime").value("7.31"))
        .andExpect(jsonPath("$.participants[0].legResults[0].legDuration").value(16))
        // Verifiera löpare utan placering (Tara Melander - felst)
        .andExpect(jsonPath("$.participants[1].name").value("Tara Melander"))
        .andExpect(jsonPath("$.participants[1].position").value(nullValue()))
        .andExpect(jsonPath("$.participants[1].finishTime").value("felst"))
        .andExpect(jsonPath("$.participants[1].legResults[2].mistakeDuration").value(370))
        .andExpect(jsonPath("$.participants[1].legResults[3].legDuration").value(nullValue()))
        // Verifiera övriga löpare
        .andExpect(jsonPath("$.participants[2].name").value("Lucia Maria Stolt"))
        .andExpect(jsonPath("$.participants[2].finishTime").value("utgått"))
        .andExpect(jsonPath("$.participants[3].name").value("Kia Ylvander"))
        .andExpect(jsonPath("$.participants[3].finishTime").value("diskv"));

    verify(tableService).getTable(databaseId, categoryId);
  }

  @Test
  void getTableWithInvalidPathVariableReturnsBadRequest() throws Exception {
    mockMvc
        .perform(get("/winsplits/events/notANumber/9").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());
  }
}
