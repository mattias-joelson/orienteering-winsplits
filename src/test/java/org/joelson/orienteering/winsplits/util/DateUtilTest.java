package org.joelson.orienteering.winsplits.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DateUtilTest {

  @Test
  void testShouldNotBeInstantiated() throws NoSuchMethodException {
    Constructor<DateUtil> constructor = DateUtil.class.getDeclaredConstructor();
    assertFalse(constructor.canAccess(null));
    constructor.setAccessible(true);

    InvocationTargetException exception =
        assertThrows(InvocationTargetException.class, constructor::newInstance);
    assertInstanceOf(InstantiationException.class, exception.getCause());
    assertEquals("Should not be instantiated.", exception.getCause().getMessage());
  }

  @Test
  void testParseLocalDate() {
    assertEquals(LocalDate.of(2026, 12, 17), DateUtil.parseLocalDate("2026-12-17"));

    String[] errorStrings = new String[] {null, "2026-12", "2026", "1712-02-30", "2026.12.17"};
    for (String s : errorStrings) {
      assertThrows(IllegalArgumentException.class, () -> DateUtil.parseLocalDate(s));
    }
  }

  private static Stream<Arguments> provideLocalTimeTestCases() {
    return Stream.of(
        Arguments.of("", null),
        Arguments.of("1:2.3", LocalTime.of(1, 2, 3)),
        Arguments.of("11:22.33", LocalTime.of(11, 22, 33)),
        Arguments.of("12.34", LocalTime.of(0, 12, 34)),
        Arguments.of("0.3", LocalTime.of(0, 0, 3)));
  }

  @ParameterizedTest(name = "[{index}] s={0} -> {1}")
  @MethodSource("provideLocalTimeTestCases")
  void testParseLocalTime(String s, LocalTime expected) {
    LocalTime actual = DateUtil.parseLocalTime(s);
    assertEquals(expected, actual);
  }

  @Test
  void testParseLocalTimeThrowingException() {
    String[] errorStrings = new String[] {null, "34", "1:.3", "90:0.3", "90.3", "9.300"};
    for (String s : errorStrings) {
      assertThrows(IllegalArgumentException.class, () -> DateUtil.parseLocalTime(s));
    }
  }

  private static Stream<Arguments> provideDurationTestCases() {
    return Stream.of(
        Arguments.of("", null),
        Arguments.of("1:2.3", Duration.ofHours(1).plusMinutes(2).plusSeconds(3)),
        Arguments.of("11:22.33", Duration.ofHours(11).plusMinutes(22).plusSeconds(33)),
        Arguments.of("12.34", Duration.ofMinutes(12).plusSeconds(34)),
        Arguments.of("0.3", Duration.ofSeconds(3)),
        Arguments.of("90:0.3", Duration.ofHours(90).plusSeconds(3)),
        Arguments.of("90.3", Duration.ofMinutes(90).plusSeconds(3)),
        Arguments.of("9.300", Duration.ofMinutes(9).plusSeconds(300)));
  }

  @ParameterizedTest(name = "[{index}] s={0} -> {1}")
  @MethodSource("provideDurationTestCases")
  void testParseDuration(String s, Duration expected) {
    Duration actual = DateUtil.parseDuration(s);
    assertEquals(expected, actual);
  }

  @Test
  void testParseDurationThrowingException() {
    String[] errorStrings = new String[] {null, "34", "1:.3"};
    for (String s : errorStrings) {
      assertThrows(IllegalArgumentException.class, () -> DateUtil.parseDuration(s));
    }
  }
}
