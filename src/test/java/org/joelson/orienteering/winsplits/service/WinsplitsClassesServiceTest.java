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
import org.joelson.orienteering.winsplits.dto.ClassDTO;
import org.joelson.orienteering.winsplits.dto.EventDTO;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WinsplitsClassesServiceTest {

  private static final int DATABASE_ID = 117096;

  @Mock private WinsplitsSessionService sessionService;

  private WinsplitsClassesService classesService;

  @BeforeEach
  void setUp() {
    classesService = new WinsplitsClassesService(sessionService);
  }

  private static Document loadHtmlDocument(String resourcePath) throws IOException {
    try (InputStream is = WinsplitsClassesServiceTest.class.getResourceAsStream(resourcePath)) {
      assertNotNull(is, "Test resource not found: " + resourcePath);
      return Jsoup.parse(
          is,
          StandardCharsets.ISO_8859_1.name(),
          "https://obasen.orientering.se/winsplits/online/sv/classes.asp?");
    }
  }

  @Test
  void getEventDataParsesClassesFromHtmlFile() throws IOException {
    Document document = loadHtmlDocument("/winsplits/classes.html");
    when(sessionService.getClassesDocument(DATABASE_ID)).thenReturn(document);

    EventDTO eventDTO = classesService.getEventData(DATABASE_ID);

    EventDTO expectedEventDTO =
        new EventDTO(
            LocalDate.of(2026, 12, 9),
            DATABASE_ID,
            "M Tiger Sports Stockholm by Night, #2",
            List.of("Centrum OK"),
            5);

    assertEquals(expectedEventDTO, eventDTO);
  }

  private static List<ClassDTO> expectedClasses() {
    return List.of(
        new ClassDTO(DATABASE_ID, 0, "Superion dam", 2, 22),
        new ClassDTO(DATABASE_ID, 2, "Hyperion dam", 18, 18),
        new ClassDTO(DATABASE_ID, 4, "Theia öppen klass", 76, 14),
        new ClassDTO(DATABASE_ID, 1, "Superion herr", 30, 22),
        new ClassDTO(DATABASE_ID, 3, "Hyperion herr", 67, 18));
  }

  @Test
  void getClassesParsesClassesFromHtmlFile() throws IOException {
    Document document = loadHtmlDocument("/winsplits/classes.html");
    when(sessionService.getClassesDocument(DATABASE_ID)).thenReturn(document);

    List<ClassDTO> classes = classesService.getClasses(DATABASE_ID);

    List<ClassDTO> expectedClasses = expectedClasses();
    assertEquals(expectedClasses.size(), classes.size());
    for (int i = 0; i < expectedClasses.size(); i++) {
      assertEquals(expectedClasses.get(i), classes.get(i));
    }
    verify(sessionService).getClassesDocument(DATABASE_ID);
  }

  @Test
  void getClassesThrowsElementNotFoundExceptionWhenContainerMissing() {
    Document document = Jsoup.parse("<html><body><div>No container here</div></body></html>");
    when(sessionService.getClassesDocument(DATABASE_ID)).thenReturn(document);

    assertThrows(ElementNotFoundException.class, () -> classesService.getClasses(DATABASE_ID));
  }

  @Test
  void getClassesThrowsElementNotFoundExceptionWhenContainerEmpty() {
    Document document = Jsoup.parse("<html><body><div class=\"container\"></div></body></html>");
    when(sessionService.getClassesDocument(DATABASE_ID)).thenReturn(document);

    assertThrows(ElementNotFoundException.class, () -> classesService.getClasses(DATABASE_ID));
  }
}
