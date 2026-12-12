package org.joelson.orienteering.winsplits.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.winsplits.dto.EventDTO;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WinsplitsEventsServiceTest {

  @Mock private WinsplitsSessionService sessionService;

  private WinsplitsEventsService eventsService;

  @BeforeEach
  void setUp() {
    eventsService = new WinsplitsEventsService(sessionService);
  }

  private static Document loadHtmlDocument(String resourcePath) throws IOException {
    try (InputStream is = WinsplitsEventsServiceTest.class.getResourceAsStream(resourcePath)) {
      assertNotNull(is, "Test resource not found: " + resourcePath);
      return Jsoup.parse(
          is,
          StandardCharsets.ISO_8859_1.name(),
          "https://obasen.orientering.se/winsplits/online/sv/events.asp?");
    }
  }

  private static List<EventDTO> expectedEvents() {
    return List.of(
        new EventDTO(
            LocalDate.of(2026, 12, 12),
            117131,
            "LiU Indoor, etapp 2",
            List.of("Linköpings OK", "LiTHe Vilse"),
            17),
        new EventDTO(
            LocalDate.of(2026, 12, 12),
            117124,
            "LiU Indoor, etapp 1",
            List.of("Linköpings OK", "LiTHe Vilse"),
            17),
        new EventDTO(
            LocalDate.of(2026, 12, 9),
            117096,
            "M Tiger Sports Stockholm by Night, #2",
            List.of("Centrum OK"),
            5),
        new EventDTO(
            LocalDate.of(2026, 12, 6), 117056, "COL Indoor, etapp 2", List.of("Chalmers OL"), 17),
        new EventDTO(
            LocalDate.of(2026, 12, 5), 117031, "COL Indoor, etapp 1", List.of("Chalmers OL"), 17),
        new EventDTO(
            LocalDate.of(2026, 11, 29),
            116938,
            "SkidO, Svenska cupen, #2, sprint + publiktävling",
            List.of("Arvidsjaurs OK", "I 19 IF"),
            20),
        new EventDTO(
            LocalDate.of(2026, 11, 28),
            116919,
            "HBG Indoor, etapp 2",
            List.of("Helsingborgs SOK"),
            19),
        new EventDTO(
            LocalDate.of(2026, 11, 28),
            116911,
            "SkidO, Svenska cupen, #1, lång + publiktävling",
            List.of("Arvidsjaurs OK", "I 19 IF"),
            21),
        new EventDTO(
            LocalDate.of(2026, 11, 28),
            116908,
            "HBG Indoor, etapp 1",
            List.of("Helsingborgs SOK"),
            19),
        new EventDTO(
            LocalDate.of(2026, 11, 22),
            116822,
            "TMOK Indoor, dag 2",
            List.of("Tumba-Mälarhöjden OK"),
            21),
        new EventDTO(
            LocalDate.of(2026, 11, 21),
            116786,
            "TMOK Indoor, dag 1",
            List.of("Tumba-Mälarhöjden OK"),
            21),
        new EventDTO(
            LocalDate.of(2026, 11, 21),
            116779,
            "Älvsbyn Indoor Orientering Challenge",
            List.of("Norrbottens OF"),
            12));
  }

  @Test
  void getEventsParsesEventsFromHtmlFile() throws IOException {
    Document document = loadHtmlDocument("/winsplits/events.html");
    when(sessionService.getEventsDocument()).thenReturn(document);

    List<EventDTO> events = eventsService.getEvents();

    List<EventDTO> expectedEvents = expectedEvents();
    assertEquals(expectedEvents.size(), events.size());
    for (int i = 0; i < expectedEvents.size(); i++) {
      assertEquals(expectedEvents.get(i), events.get(i));
    }
    verify(sessionService).getEventsDocument();
  }

  @Test
  void getEventsThrowsElementNotFoundExceptionWhenContainerMissing() {
    Document document = Jsoup.parse("<html><body><div>No container here</div></body></html>");
    when(sessionService.getEventsDocument()).thenReturn(document);

    assertThrows(ElementNotFoundException.class, () -> eventsService.getEvents());
  }
}
