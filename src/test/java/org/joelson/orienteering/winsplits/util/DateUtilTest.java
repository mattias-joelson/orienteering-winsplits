package org.joelson.orienteering.winsplits.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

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
  }

  @ParameterizedTest(name = "[{index}] s={0}")
  @NullSource
  @ValueSource(strings = {"2026-12", "2026", "1712-02-30", "2026.12.17"})
  void testParseLocalDateThrowingException(String s) {
    assertThrows(IllegalArgumentException.class, () -> DateUtil.parseLocalDate(s));
  }

  private static Stream<Arguments> provideLocalTimeTestCases() {
    return Stream.of(
        Arguments.of("", null),
        Arguments.of("1:20.30", LocalTime.of(1, 20, 30)),
        Arguments.of("11:22.33", LocalTime.of(11, 22, 33)),
        Arguments.of("59.59", LocalTime.of(0, 59, 59)),
        Arguments.of("12.34", LocalTime.of(0, 12, 34)),
        Arguments.of("0.30", LocalTime.of(0, 0, 30)));
  }

  @ParameterizedTest(name = "[{index}] s={0} -> {1}")
  @MethodSource("provideLocalTimeTestCases")
  void testParseLocalTime(String s, LocalTime expected) {
    LocalTime actual = DateUtil.parseLocalTime(s);
    assertEquals(expected, actual);
  }

  @ParameterizedTest(name = "[{index}] s={0}")
  @NullSource
  @ValueSource(
      strings = {
        "34",
        "1:.3",
        "1:2.30",
        "1:20.3",
        "90:0.3",
        "90.3",
        "9.300",
        "-11:22.33",
        "+11:+22.33",
        "+11:22.+33",
        "-22.33",
        "-0.33",
        "60.59",
        "59.60",
        "++0.30",
        "0.3"
      })
  void testParseLocalTimeThrowingException(String s) {
    assertThrows(IllegalArgumentException.class, () -> DateUtil.parseLocalTime(s));
  }

  private static Stream<Arguments> provideDurationTestCases() {
    return Stream.of(
        Arguments.of("", null),
        Arguments.of("1:20.30", 3600 + 20 * 60 + 30),
        Arguments.of("11:22.33", 11 * 3600 + 22 * 60 + 33),
        Arguments.of("-11:22.33", -11 * 3600 - 22 * 60 - 33),
        Arguments.of("+3.48", 3 * 60 + 48),
        Arguments.of("-3.48", -3 * 60 - 48),
        Arguments.of("59.59", 59 * 60 + 59),
        Arguments.of("12.34", 12 * 60 + 34),
        Arguments.of("0.30", 30),
        Arguments.of("-0.33", -33),
        Arguments.of("-0:00.33", -33),
        Arguments.of("90:00.03", 90 * 3600 + 3),
        Arguments.of("596523:14.07", Integer.MAX_VALUE),
        Arguments.of("-596523:14.08", Integer.MIN_VALUE));
  }

  @ParameterizedTest(name = "[{index}] s={0} -> {1}")
  @MethodSource("provideDurationTestCases")
  void testParseDuration(String s, Integer expected) {
    Integer actual = DateUtil.parseDuration(s);
    assertEquals(expected, actual);
  }

  @ParameterizedTest(name = "[{index}] s={0}")
  @NullSource
  @ValueSource(
      strings = {
        "34",
        "1:.3",
        "90.3",
        "9.300",
        "60.59",
        "59.60",
        "++0.30",
        "1:2.3",
        "0.3",
        "90:0:30",
        "596523:14.08",
        "-596523:14.09",
        "1000000:00.00"
      })
  void testParseDurationThrowingException(String s) {
    assertThrows(IllegalArgumentException.class, () -> DateUtil.parseDuration(s));
  }
}
