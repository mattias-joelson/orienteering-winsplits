package org.joelson.orienteering.winsplits.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class WinsplitsUrlServiceTest {

  private static final String DEFAULT_URL = "https://orientering.se";
  private static final String EVENTS_URL = "https://orientering.se";
  private static final String CLASSES_URL = "https://orientering.se";
  private static final String TABLE_URL = "https://orientering.se";

  private WinsplitsUrlService service;

  @BeforeEach
  void setUp() {
    service = new WinsplitsUrlService();
    ReflectionTestUtils.setField(service, "defaultUrl", DEFAULT_URL);
    ReflectionTestUtils.setField(service, "eventsUrl", EVENTS_URL);
    ReflectionTestUtils.setField(service, "classesUrl", CLASSES_URL);
    ReflectionTestUtils.setField(service, "tableUrl", TABLE_URL);
  }

  @Test
  void testGetDefaultUrl() {
    assertEquals(DEFAULT_URL, service.getDefaultUrl());
  }

  @Test
  void testGetEventsUrl() {
    assertEquals(EVENTS_URL, service.getEventsUrl());
  }

  @Test
  void testGetClassesUrl() {
    assertEquals(CLASSES_URL + "?databaseId=12345", service.getClassesUrl(12345));
  }

  @Test
  void testGetTableSettingsUrl() {
    assertEquals(
        DEFAULT_URL + "?page=table&databaseId=12345&categoryId=67",
        service.getTableSettingsUrl(12345, 67));
  }

  @Test
  void testGetTableUrl() {
    assertEquals(TABLE_URL + "?databaseId=12345&categoryId=67", service.getTableUrl(12345, 67));
  }
}
