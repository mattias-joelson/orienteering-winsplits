package org.joelson.orienteering.common.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class ElementNotFoundExceptionTest {

  public static final String EVENTS_NOT_FOUND = "Events not found.";
  public static final String CLASS_NOT_FOUND = "Event class not found.";
  public static final Map<String, Object> DATABASE_ID = Map.of("databaseId", 4711);
  public static final String EVENT_CLASS_RESULT_NOT_FOUND = "Event class result not found.";
  public static final Map<String, Object> EVENT_CLASS_ID = Map.of("eventId", 123, "classId", 12);

  public static Stream<Arguments> providExceptionsForProblemDetail() {

    return Stream.of(
        Arguments.of(new ElementNotFoundException(EVENTS_NOT_FOUND), EVENTS_NOT_FOUND, null),
        Arguments.of(
            new ElementNotFoundException(EVENTS_NOT_FOUND, Map.of()), EVENTS_NOT_FOUND, null),
        Arguments.of(
            new ElementNotFoundException(CLASS_NOT_FOUND, DATABASE_ID),
            CLASS_NOT_FOUND,
            DATABASE_ID),
        Arguments.of(
            new ElementNotFoundException(EVENT_CLASS_RESULT_NOT_FOUND, EVENT_CLASS_ID),
            EVENT_CLASS_RESULT_NOT_FOUND,
            EVENT_CLASS_ID));
  }

  @ParameterizedTest
  @MethodSource("providExceptionsForProblemDetail")
  void testToProblemDetail(
      ElementNotFoundException exception,
      String expectedDetail,
      Map<String, Object> expectedProperties) {
    ProblemDetail problemDetail = exception.toProblemDetail();

    assertEquals(HttpStatus.NOT_FOUND.value(), problemDetail.getStatus());
    assertEquals(expectedDetail, problemDetail.getDetail());
    assertEquals(expectedDetail, exception.getMessage());

    if (expectedProperties == null || expectedProperties.isEmpty()) {
      assertNull(problemDetail.getProperties());
    } else {
      assertEquals(expectedProperties, problemDetail.getProperties());
    }
  }
}
