package org.joelson.orienteering.winsplits.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ParamUtilTest {

  @Test
  void testShouldNotBeInstantiated() throws NoSuchMethodException {
    Constructor<ParamUtil> constructor = ParamUtil.class.getDeclaredConstructor();
    assertFalse(constructor.canAccess(null));
    constructor.setAccessible(true);

    InvocationTargetException exception =
        assertThrows(InvocationTargetException.class, constructor::newInstance);
    assertInstanceOf(InstantiationException.class, exception.getCause());
    assertEquals("Should not be instantiated.", exception.getCause().getMessage());
  }

  private static Stream<Arguments> provideValidParameterCases() {
    return Stream.of(
        Arguments.of("classes.asp?databaseId=12345", "databaseId", "12345"),
        Arguments.of("table.asp?databaseId=12345&categoryId=67", "databaseId", "12345"),
        Arguments.of(
            "table.asp?databaseId=456&databaseId=12345&categoryId=67", "databaseId", "456"),
        Arguments.of("table.asp?databaseId=12345&categoryId=67", "categoryId", "67"),
        Arguments.of("default.asp?page=table&databaseId=100&categoryId=1", "databaseId", "100"),
        Arguments.of("table.asp?databaseId=&categoryId=67", "databaseId", ""),
        Arguments.of("table.asp?databaseId=", "databaseId", ""));
  }

  @ParameterizedTest(name = "[{index}] url={0}, param={1} -> {2}")
  @MethodSource("provideValidParameterCases")
  void testGetParameter(String url, String parameter, String expected) {
    assertEquals(expected, ParamUtil.getParameter(url, parameter));
  }

  public static Stream<Arguments> provideInvalidParameterCases() {
    return Stream.of(
        Arguments.of("table.asp?databaseId=12345", "categoryId"),
        Arguments.of("table.asp?databasId=12345", "databaseId"),
        Arguments.of("table.asp?databaseId12345", "databaseId"));
  }

  @ParameterizedTest(name = "[{index}] url={0}, parameter={1} -> NoSuchElementException")
  @MethodSource("provideInvalidParameterCases")
  void testGetParameterInvalidThrowsException(String url, String parameter) {
    assertThrows(NoSuchElementException.class, () -> ParamUtil.getParameter(url, parameter));
  }
}
