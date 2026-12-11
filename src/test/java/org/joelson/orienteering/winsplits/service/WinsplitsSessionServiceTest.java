package org.joelson.orienteering.winsplits.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WinsplitsSessionServiceTest {

  private static final String DEFAULT_URL = "https://orientering.se/default.asp";
  private static final String EVENTS_URL = "https://orientering.se/events.asp";
  private static final String CLASSES_URL = "https://orientering.se/classes.asp";
  private static final String SETTINGS_URL = "https://orientering.se/settings.asp";
  private static final String TABLE_URL = "https://orientering.se/table.asp";

  @Mock private WinsplitsUrlService urlService;
  @Mock private Connection session;

  private WinsplitsSessionService service;

  @BeforeEach
  void setUp() {
    service = new WinsplitsSessionService(urlService);
  }

  @Test
  void getEventsDocumentInitializesSessionOnceAndFetchesEvents() throws IOException {
    Connection defaultReq = mock(Connection.class);
    Connection eventsReq = mock(Connection.class);
    Document expectedDoc = Document.createShell(EVENTS_URL);

    when(urlService.getDefaultUrl()).thenReturn(DEFAULT_URL);
    when(urlService.getEventsUrl()).thenReturn(EVENTS_URL);
    when(session.newRequest(DEFAULT_URL)).thenReturn(defaultReq);
    when(session.newRequest(EVENTS_URL)).thenReturn(eventsReq);
    when(eventsReq.get()).thenReturn(expectedDoc);

    try (MockedStatic<Jsoup> jsoup = mockStatic(Jsoup.class)) {
      jsoup.when(Jsoup::newSession).thenReturn(session);

      Document first = service.getEventsDocument();
      Document second = service.getEventsDocument();

      assertSame(expectedDoc, first);
      assertSame(expectedDoc, second);
      jsoup.verify(Jsoup::newSession, times(1));
      verify(defaultReq, times(1)).get();
      verify(eventsReq, times(2)).get();
    }
  }

  @Test
  void getClassesDocumentReusesSessionAndFetchesClasses() throws IOException {
    Connection defaultReq = mock(Connection.class);
    Connection classesReq = mock(Connection.class);
    Document expectedDoc = Document.createShell(CLASSES_URL);

    when(urlService.getDefaultUrl()).thenReturn(DEFAULT_URL);
    when(urlService.getClassesUrl(100)).thenReturn(CLASSES_URL);
    when(session.newRequest(DEFAULT_URL)).thenReturn(defaultReq);
    when(session.newRequest(CLASSES_URL)).thenReturn(classesReq);
    when(classesReq.get()).thenReturn(expectedDoc);

    try (MockedStatic<Jsoup> jsoup = mockStatic(Jsoup.class)) {
      jsoup.when(Jsoup::newSession).thenReturn(session);

      Document result = service.getClassesDocument(100);

      assertSame(expectedDoc, result);
      verify(defaultReq, times(1)).get();
      verify(classesReq, times(1)).get();
    }
  }

  @Test
  void getTableDocumentPostsSettingsOnceAndFetchesTable() throws IOException {
    Connection defaultReq = mock(Connection.class);
    Connection settingsReq = mock(Connection.class);
    Connection tableReq = mock(Connection.class);
    Document expectedDoc = Document.createShell(TABLE_URL);

    when(urlService.getDefaultUrl()).thenReturn(DEFAULT_URL);
    when(urlService.getTableSettingsUrl(100, 1)).thenReturn(SETTINGS_URL);
    when(urlService.getTableUrl(100, 1)).thenReturn(TABLE_URL);

    when(session.newRequest(DEFAULT_URL)).thenReturn(defaultReq);
    when(session.newRequest(SETTINGS_URL)).thenReturn(settingsReq);
    when(session.newRequest(TABLE_URL)).thenReturn(tableReq);

    when(settingsReq.data(anyString(), anyString())).thenReturn(settingsReq);
    when(settingsReq.method(Connection.Method.POST)).thenReturn(settingsReq);
    when(tableReq.get()).thenReturn(expectedDoc);

    try (MockedStatic<Jsoup> jsoup = mockStatic(Jsoup.class)) {
      jsoup.when(Jsoup::newSession).thenReturn(session);

      Document first = service.getTableDocument(100, 1);
      Document second = service.getTableDocument(100, 1);

      assertSame(expectedDoc, first);
      assertSame(expectedDoc, second);

      verify(settingsReq).data("settingsFontSize", "8");
      verify(settingsReq).data("settingsStartTimes", "on");
      verify(settingsReq).data("settingsShowPlaces", "on");
      verify(settingsReq).data("settingsFinishTimes", "on");
      verify(settingsReq).data("settingsToolTips", "on");
      verify(settingsReq).data("settingsTimeLossConditionTime", "0.20");
      verify(settingsReq).data("settingsTimeLossConditionPercent", "20");
      verify(settingsReq).data("updateSettings", "OK");
      verify(settingsReq).method(Connection.Method.POST);
      verify(settingsReq, times(1)).execute();
      verify(tableReq, times(2)).get();
    }
  }

  @Test
  void getEventsDocumentWrapsIOException() throws IOException {
    Connection defaultReq = mock(Connection.class);
    Connection eventsReq = mock(Connection.class);

    when(urlService.getDefaultUrl()).thenReturn(DEFAULT_URL);
    when(urlService.getEventsUrl()).thenReturn(EVENTS_URL);
    when(session.newRequest(DEFAULT_URL)).thenReturn(defaultReq);
    when(session.newRequest(EVENTS_URL)).thenReturn(eventsReq);
    when(eventsReq.get()).thenThrow(new IOException("Events fetch failed"));

    try (MockedStatic<Jsoup> jsoup = mockStatic(Jsoup.class)) {
      jsoup.when(Jsoup::newSession).thenReturn(session);

      assertThrows(RuntimeException.class, () -> service.getEventsDocument());
    }
  }

  @Test
  void getClassesDocumentWrapsIOException() throws IOException {
    Connection defaultReq = mock(Connection.class);
    Connection classesReq = mock(Connection.class);

    when(urlService.getDefaultUrl()).thenReturn(DEFAULT_URL);
    when(urlService.getClassesUrl(100)).thenReturn(CLASSES_URL);
    when(session.newRequest(DEFAULT_URL)).thenReturn(defaultReq);
    when(session.newRequest(CLASSES_URL)).thenReturn(classesReq);
    when(classesReq.get()).thenThrow(new IOException("Classes fetch failed"));

    try (MockedStatic<Jsoup> jsoup = mockStatic(Jsoup.class)) {
      jsoup.when(Jsoup::newSession).thenReturn(session);

      assertThrows(RuntimeException.class, () -> service.getClassesDocument(100));
    }
  }

  @Test
  void getTableDocumentWrapsIOException() throws IOException {
    Connection defaultReq = mock(Connection.class);
    Connection settingsReq = mock(Connection.class);
    Connection tableReq = mock(Connection.class);

    when(urlService.getDefaultUrl()).thenReturn(DEFAULT_URL);
    when(urlService.getTableSettingsUrl(100, 1)).thenReturn(SETTINGS_URL);
    when(urlService.getTableUrl(100, 1)).thenReturn(TABLE_URL);
    when(session.newRequest(DEFAULT_URL)).thenReturn(defaultReq);
    when(session.newRequest(SETTINGS_URL)).thenReturn(settingsReq);
    when(session.newRequest(TABLE_URL)).thenReturn(tableReq);
    when(settingsReq.data(anyString(), anyString())).thenReturn(settingsReq);
    when(settingsReq.method(Connection.Method.POST)).thenReturn(settingsReq);
    when(tableReq.get()).thenThrow(new IOException("Table fetch failed"));

    try (MockedStatic<Jsoup> jsoup = mockStatic(Jsoup.class)) {
      jsoup.when(Jsoup::newSession).thenReturn(session);

      assertThrows(RuntimeException.class, () -> service.getTableDocument(100, 1));
    }
  }
}
