package org.joelson.orienteering.winsplits.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DateUtil {

  private static final String INVALID_TIME_FORMAT_HH_MM_SS =
      "Invalid time format [+|-][[HH:]m]m.ss: ";

  private static final Pattern VALID_TIME_PATTERN =
      Pattern.compile("^([+-])?(?:(\\d+):([0-5]\\d)|([0-5]?\\d))\\.([0-5]\\d)$");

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

  private record ParsedTime(boolean negative, int hours, int minutes, int seconds) {
    LocalTime toLocalTime() {
      if (negative) {
        throw new IllegalArgumentException("Negative time not allowed for LocalTime");
      }
      return LocalTime.of(hours, minutes, seconds);
    }

    int toSeconds() {
      long sumSeconds = hours * 3600L + minutes * 60L + seconds;
      return Math.toIntExact(negative ? -sumSeconds : sumSeconds);
    }
  }

  private static ParsedTime parseTime(String s) {
    Matcher matcher = VALID_TIME_PATTERN.matcher(s);
    if (!matcher.matches()) {
      throw new IllegalArgumentException(INVALID_TIME_FORMAT_HH_MM_SS + s);
    }
    boolean negative = "-".equals(matcher.group(1));
    String hoursStr = matcher.group(2);
    int hours = (hoursStr != null) ? Integer.parseInt(hoursStr) : 0;
    int minutes = Integer.parseInt((hoursStr != null) ? matcher.group(3) : matcher.group(4));
    int seconds = Integer.parseInt(matcher.group(5));
    return new ParsedTime(negative, hours, minutes, seconds);
  }

  public static LocalTime parseLocalTime(String s) {
    try {
      if (s.isEmpty()) {
        return null;
      }
      return parseTime(s).toLocalTime();
    } catch (RuntimeException e) {
      throw new IllegalArgumentException(INVALID_TIME_FORMAT_HH_MM_SS + s);
    }
  }

  public static Integer parseDuration(String s) {
    try {
      if (s.isEmpty()) {
        return null;
      }
      return parseTime(s).toSeconds();
    } catch (RuntimeException e) {
      throw new IllegalArgumentException(INVALID_TIME_FORMAT_HH_MM_SS + s);
    }
  }
}
