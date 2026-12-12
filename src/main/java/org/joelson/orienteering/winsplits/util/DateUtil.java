package org.joelson.orienteering.winsplits.util;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

public class DateUtil {

  private DateUtil() throws InstantiationException {
    throw new InstantiationException("Should not be instantiated.");
  }

  public static LocalDate parseLocalDate(String s) {
    try {
      return LocalDate.parse(s);
    } catch (RuntimeException e) {
      throw new IllegalArgumentException("Invalid date format YYYY-MM-dd: " + s);
    }
  }

  private record ParsedTime(int hours, int minutes, int seconds) {}

  private static ParsedTime parseTime(String s) {
    int minutesDivider = s.indexOf(':');
    int hours = (minutesDivider > 0) ? Integer.parseInt(s.substring(0, minutesDivider)) : 0;
    int secondsDivider = s.indexOf('.', minutesDivider);
    if (secondsDivider < 0) {
      throw new IllegalArgumentException("Invalid time format [HH:]mm.ss: " + s);
    }
    int minutes = Integer.parseInt(s.substring(minutesDivider + 1, secondsDivider));
    int seconds = Integer.parseInt(s.substring(secondsDivider + 1));
    return new ParsedTime(hours, minutes, seconds);
  }

  public static LocalTime parseLocalTime(String s) {
    try {
      if (s.isEmpty()) {
        return null;
      }
      ParsedTime parsedTime = parseTime(s);
      return LocalTime.of(parsedTime.hours, parsedTime.minutes, parsedTime.seconds);
    } catch (RuntimeException e) {
      throw new IllegalArgumentException("Invalid time format [HH:]mm.ss: " + s);
    }
  }

  public static Duration parseDuration(String s) {
    try {
      if (s.isEmpty()) {
        return null;
      }
      ParsedTime parsedTime = parseTime(s);
      return Duration.ofHours(parsedTime.hours)
          .plusMinutes(parsedTime.minutes)
          .plusSeconds(parsedTime.seconds);
    } catch (RuntimeException e) {
      throw new IllegalArgumentException("Invalid time format [HH:]mm.ss: " + s);
    }
  }
}
