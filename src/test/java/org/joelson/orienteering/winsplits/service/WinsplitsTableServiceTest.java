package org.joelson.orienteering.winsplits.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.List;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.winsplits.dto.LegDTO;
import org.joelson.orienteering.winsplits.dto.LegResultDTO;
import org.joelson.orienteering.winsplits.dto.ParticipantDTO;
import org.joelson.orienteering.winsplits.dto.TableDTO;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WinsplitsTableServiceTest {

  @Mock private WinsplitsSessionService sessionService;

  private WinsplitsTableService tableService;

  @BeforeEach
  void setUp() {
    tableService = new WinsplitsTableService(sessionService);
  }

  private static Document loadHtmlDocument(String resourcePath) throws IOException {
    try (InputStream is = WinsplitsTableServiceTest.class.getResourceAsStream(resourcePath)) {
      assertNotNull(is, "Test resource not found: " + resourcePath);
      return Jsoup.parse(
          is,
          StandardCharsets.ISO_8859_1.name(),
          "https://obasen.orientering.se/winsplits/online/sv/table.asp?");
    }
  }

  private static TableDTO expectedTable() {
    List<LegDTO> legs =
        List.of(
            new LegDTO(0, 44),
            new LegDTO(44, 36),
            new LegDTO(36, 46),
            new LegDTO(46, 41),
            new LegDTO(41, 37),
            new LegDTO(37, 53),
            new LegDTO(53, 60),
            new LegDTO(60, 61),
            new LegDTO(61, 62),
            new LegDTO(62, 63),
            new LegDTO(63, 50),
            new LegDTO(50, 54),
            new LegDTO(54, 38),
            new LegDTO(38, 91),
            new LegDTO(91, 94),
            new LegDTO(94, 88),
            new LegDTO(88, 80),
            new LegDTO(80, 73),
            new LegDTO(73, 67),
            new LegDTO(67, 71),
            new LegDTO(71, 72),
            new LegDTO(72, 83),
            new LegDTO(83, 90),
            new LegDTO(90, 93),
            new LegDTO(93, 100),
            new LegDTO(100, 0));

    List<ParticipantDTO> participants =
        List.of(
            new ParticipantDTO(
                "Hanna Kryh Öberg",
                "Malmö OK",
                1,
                LocalTime.of(10, 50, 0),
                "49.18",
                List.of(
                    new LegResultDTO(false, 22, null, 13, 7, false, 22, 13, 7),
                    new LegResultDTO(false, 17, null, 10, 3, false, 39, 9, 9),
                    new LegResultDTO(false, 65, null, 7, 14, false, 104, 7, 23),
                    new LegResultDTO(false, 338, null, 5, 70, false, 442, 5, 74),
                    new LegResultDTO(false, 17, null, 1, 0, false, 459, 5, 74),
                    new LegResultDTO(false, 37, null, 1, -10, false, 496, 5, 45),
                    new LegResultDTO(false, 116, null, 2, 6, false, 612, 1, -3),
                    new LegResultDTO(false, 174, null, 3, 50, false, 786, 1, -12),
                    new LegResultDTO(false, 17, null, 1, 0, false, 803, 1, -17),
                    new LegResultDTO(false, 33, null, 9, 4, false, 836, 1, -14),
                    new LegResultDTO(false, 233, null, 12, 65, false, 1069, 2, 21),
                    new LegResultDTO(false, 12, null, 5, 2, false, 1081, 2, 23),
                    new LegResultDTO(false, 204, 60, 14, 100, false, 1285, 2, 31),
                    new LegResultDTO(false, 346, null, 6, 92, false, 1631, 2, 99),
                    new LegResultDTO(false, 15, null, 2, 3, false, 1646, 2, 95),
                    new LegResultDTO(false, 326, 115, 21, 137, false, 1972, 2, 208),
                    new LegResultDTO(false, 33, null, 5, 4, false, 2005, 2, 202),
                    new LegResultDTO(false, 100, null, 2, 9, false, 2105, 1, -89),
                    new LegResultDTO(false, 30, null, 2, 1, false, 2135, 1, -88),
                    new LegResultDTO(false, 161, null, 1, -15, false, 2296, 1, -162),
                    new LegResultDTO(false, 48, null, 20, 15, false, 2344, 1, -160),
                    new LegResultDTO(false, 282, 196, 45, 203, false, 2626, 2, 29),
                    new LegResultDTO(false, 50, null, 3, 3, false, 2676, 1, -55),
                    new LegResultDTO(false, 9, null, 7, 2, false, 2685, 1, -64),
                    new LegResultDTO(false, 270, 101, 12, 171, false, 2955, 1, -140),
                    new LegResultDTO(false, 3, null, 1, 0, false, 2958, 1, -140))),
            new ParticipantDTO(
                "Anna-Clara Wistedt",
                "Sundbybergs IK",
                2,
                LocalTime.of(11, 6, 0),
                "51.38",
                List.of(
                    new LegResultDTO(false, 32, null, 34, 17, false, 32, 34, 17),
                    new LegResultDTO(false, 15, null, 3, 1, false, 47, 22, 17),
                    new LegResultDTO(false, 118, 56, 33, 67, false, 165, 30, 84),
                    new LegResultDTO(false, 591, 231, 18, 323, false, 756, 19, 388),
                    new LegResultDTO(false, 27, null, 26, 10, false, 783, 19, 398),
                    new LegResultDTO(false, 71, null, 19, 34, false, 854, 18, 403),
                    new LegResultDTO(false, 138, null, 7, 28, false, 992, 13, 380),
                    new LegResultDTO(false, 124, null, 1, -13, false, 1116, 7, 330),
                    new LegResultDTO(false, 17, null, 1, 0, false, 1133, 7, 330),
                    new LegResultDTO(false, 40, null, 22, 11, false, 1173, 7, 337),
                    new LegResultDTO(false, 186, null, 4, 18, false, 1359, 5, 311),
                    new LegResultDTO(false, 11, null, 2, 1, false, 1370, 5, 312),
                    new LegResultDTO(false, 174, null, 9, 70, false, 1544, 5, 290),
                    new LegResultDTO(false, 254, null, 1, -24, false, 1798, 4, 266),
                    new LegResultDTO(false, 18, null, 6, 6, false, 1816, 4, 265),
                    new LegResultDTO(false, 237, null, 7, 48, false, 2053, 4, 289),
                    new LegResultDTO(false, 32, null, 3, 3, false, 2085, 4, 282),
                    new LegResultDTO(false, 157, null, 7, 66, false, 2242, 3, 137),
                    new LegResultDTO(false, 31, null, 4, 2, false, 2273, 3, 138),
                    new LegResultDTO(false, 278, 80, 16, 117, false, 2551, 3, 255),
                    new LegResultDTO(false, 39, null, 3, 6, false, 2590, 3, 246),
                    new LegResultDTO(false, 92, null, 3, 13, false, 2682, 3, 85),
                    new LegResultDTO(false, 49, null, 2, 2, false, 2731, 2, 55),
                    new LegResultDTO(false, 18, null, 42, 11, false, 2749, 2, 64),
                    new LegResultDTO(false, 346, 166, 20, 247, false, 3095, 2, 140),
                    new LegResultDTO(false, 3, null, 1, 0, false, 3098, 2, 140))),
            new ParticipantDTO(
                "Tina Näsman Landh",
                "Sundbybergs IK",
                3,
                LocalTime.of(10, 52, 0),
                "52.19",
                List.of(
                    new LegResultDTO(false, 21, null, 11, 6, false, 21, 11, 6),
                    new LegResultDTO(false, 19, null, 15, 5, false, 40, 12, 10),
                    new LegResultDTO(false, 61, null, 5, 10, false, 101, 5, 20),
                    new LegResultDTO(false, 309, null, 4, 41, false, 410, 4, 42),
                    new LegResultDTO(false, 31, null, 42, 14, false, 441, 4, 56),
                    new LegResultDTO(false, 47, null, 2, 10, false, 488, 3, 37),
                    new LegResultDTO(false, 156, null, 12, 46, false, 644, 5, 32),
                    new LegResultDTO(false, 203, null, 5, 79, false, 847, 3, 61),
                    new LegResultDTO(false, 25, null, 19, 8, false, 872, 4, 69),
                    new LegResultDTO(false, 60, 28, 44, 31, false, 932, 4, 96),
                    new LegResultDTO(false, 184, null, 3, 16, false, 1116, 3, 68),
                    new LegResultDTO(false, 14, null, 14, 4, false, 1130, 3, 72),
                    new LegResultDTO(false, 208, 49, 15, 104, false, 1338, 3, 84),
                    new LegResultDTO(false, 499, 151, 16, 245, false, 1837, 5, 305),
                    new LegResultDTO(false, 22, null, 27, 10, false, 1859, 5, 308),
                    new LegResultDTO(false, 239, null, 8, 50, false, 2098, 5, 334),
                    new LegResultDTO(false, 50, null, 43, 21, false, 2148, 5, 345),
                    new LegResultDTO(false, 331, 189, 20, 240, false, 2479, 4, 374),
                    new LegResultDTO(false, 32, null, 5, 3, false, 2511, 4, 376),
                    new LegResultDTO(false, 196, null, 6, 35, false, 2707, 4, 411),
                    new LegResultDTO(false, 54, null, 34, 21, false, 2761, 4, 417),
                    new LegResultDTO(false, 92, null, 3, 13, false, 2853, 4, 256),
                    new LegResultDTO(false, 73, null, 19, 26, false, 2926, 3, 250),
                    new LegResultDTO(false, 11, null, 18, 4, false, 2937, 3, 252),
                    new LegResultDTO(false, 198, null, 7, 99, false, 3135, 3, 180),
                    new LegResultDTO(false, 4, null, 13, 1, false, 3139, 3, 181))),
            new ParticipantDTO(
                "Marianne Hörberg",
                "OK Roxen",
                null,
                LocalTime.of(11, 27, 0),
                "felst",
                List.of(
                    new LegResultDTO(false, 23, null, null, null, false, 23, 15, 8),
                    new LegResultDTO(false, 20, null, null, 6, false, 43, 18, 13),
                    new LegResultDTO(false, 60, null, null, 9, false, 103, 6, 22),
                    new LegResultDTO(false, 732, 330, 31, 464, false, 835, 26, 467),
                    new LegResultDTO(false, 27, null, 26, 10, false, 862, 25, 477),
                    new LegResultDTO(false, 62, null, 10, 25, false, 924, 21, 473),
                    new LegResultDTO(false, 128, null, 4, 18, false, 1052, 16, 440),
                    new LegResultDTO(false, 616, 399, 36, 492, false, 1668, 25, 882),
                    new LegResultDTO(false, 24, null, 16, 7, false, 1692, 24, 889),
                    new LegResultDTO(false, 41, null, 25, 12, false, 1733, 24, 897),
                    new LegResultDTO(false, 192, null, 5, 24, false, 1925, 20, 877),
                    new LegResultDTO(false, 14, null, 14, 4, false, 1939, 20, 881),
                    new LegResultDTO(false, 269, 97, 23, 165, false, 2208, 18, 954),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, 2669, null, null),
                    new LegResultDTO(false, 315, null, 20, 126, false, 2984, null, null),
                    new LegResultDTO(false, 47, null, 36, 18, false, 3031, null, null),
                    new LegResultDTO(false, 187, null, 11, 96, false, 3218, null, null),
                    new LegResultDTO(false, 533, 498, 46, 504, false, 3751, null, null),
                    new LegResultDTO(false, 208, null, 7, 47, false, 3959, null, null),
                    new LegResultDTO(false, 45, null, 11, 12, false, 4004, null, null),
                    new LegResultDTO(false, 148, null, 33, 69, false, 4152, null, null),
                    new LegResultDTO(false, 77, null, 22, 30, false, 4229, null, null),
                    new LegResultDTO(false, 19, null, 43, 12, false, 4248, null, null),
                    new LegResultDTO(false, 311, 110, 17, 212, false, 4559, null, null),
                    new LegResultDTO(false, 4, null, 13, 1, false, 4563, null, null))),
            new ParticipantDTO(
                "Sara Helander",
                "Domnarvets GOIF",
                null,
                LocalTime.of(11, 10, 0),
                "felst",
                List.of(
                    new LegResultDTO(false, 22, null, 13, 7, false, 22, 13, 7),
                    new LegResultDTO(false, 20, null, 22, 6, false, 42, 15, 12),
                    new LegResultDTO(false, 472, 370, 51, 421, false, 514, 50, 433),
                    new LegResultDTO(false, 782, null, 35, 514, false, 1296, 41, 928),
                    new LegResultDTO(false, 22, null, 12, 5, false, 1318, 41, 933),
                    new LegResultDTO(false, 129, 39, 37, 92, false, 1447, 38, 996),
                    new LegResultDTO(false, 691, 475, 48, 581, false, 2138, 46, 1526),
                    new LegResultDTO(false, 401, null, 27, 277, false, 2539, 40, 1753),
                    new LegResultDTO(false, 26, null, 25, 9, false, 2565, 39, 1762),
                    new LegResultDTO(false, 143, 92, 48, 114, false, 2708, 40, 1872),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, 2937, null, null),
                    new LegResultDTO(false, 192, null, 12, 88, false, 3129, null, null),
                    new LegResultDTO(false, 549, null, 18, 295, false, 3678, null, null),
                    new LegResultDTO(false, 23, null, 31, 11, false, 3701, null, null),
                    new LegResultDTO(false, 417, null, 28, 228, false, 4118, null, null),
                    new LegResultDTO(false, 37, null, 17, 8, false, 4155, null, null),
                    new LegResultDTO(false, 884, 659, 40, 793, false, 5039, null, null),
                    new LegResultDTO(false, 42, null, 26, 13, false, 5081, null, null),
                    new LegResultDTO(false, 318, null, 24, 157, false, 5399, null, null),
                    new LegResultDTO(false, 51, null, 29, 18, false, 5450, null, null),
                    new LegResultDTO(false, 132, null, 23, 53, false, 5582, null, null),
                    new LegResultDTO(false, 749, 658, 45, 702, false, 6331, null, null),
                    new LegResultDTO(false, 16, null, 39, 9, false, 6347, null, null),
                    new LegResultDTO(false, 212, null, 10, 113, false, 6559, null, null),
                    new LegResultDTO(false, 6, null, 43, 3, false, 6565, null, null))),
            new ParticipantDTO(
                "Elisabet Lundgren Rapp",
                "OK Skogshjortarna",
                null,
                LocalTime.of(11, 22, 0),
                "utgått",
                List.of(
                    new LegResultDTO(false, 81, null, 51, 66, false, 81, 51, 66),
                    new LegResultDTO(false, 27, null, 39, 13, false, 108, 50, 78),
                    new LegResultDTO(false, 275, null, 49, 224, false, 383, 49, 302),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, 1968, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, 2265, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, 2518, null, null),
                    new LegResultDTO(false, 164, null, 50, 135, false, 2682, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null))),
            new ParticipantDTO(
                "Johanna Öberg",
                "OK Hällen",
                null,
                LocalTime.of(11, 16, 0),
                "utgått",
                List.of(
                    new LegResultDTO(false, 18, null, 5, 3, false, 18, 5, 3),
                    new LegResultDTO(false, 14, null, 1, 0, false, 32, 2, 2),
                    new LegResultDTO(false, 66, null, 9, 15, false, 98, 3, 17),
                    new LegResultDTO(false, 735, null, 32, 467, false, 833, 25, 465),
                    new LegResultDTO(false, 25, null, 21, 8, false, 858, 24, 473),
                    new LegResultDTO(false, 931, 818, 49, 894, false, 1789, 46, 1338),
                    new LegResultDTO(false, 312, null, 34, 202, false, 2101, 45, 1489),
                    new LegResultDTO(false, 2119, 1721, 50, 1995, false, 4220, 50, 3434),
                    new LegResultDTO(false, 19, null, 4, 2, false, 4239, 50, 3436),
                    new LegResultDTO(false, 39, null, 21, 10, false, 4278, 50, 3442),
                    new LegResultDTO(false, 634, 227, 45, 466, false, 4912, 49, 3864),
                    new LegResultDTO(false, 11, null, 2, 1, false, 4923, 49, 3865),
                    new LegResultDTO(false, 592, 278, 41, 488, false, 5515, 49, 4261),
                    new LegResultDTO(false, 767, null, 38, 513, false, 6282, 47, 4750),
                    new LegResultDTO(false, 12, null, 1, -3, false, 6294, 47, 4743),
                    new LegResultDTO(false, 1435, 975, 50, 1246, false, 7729, 48, 5965),
                    new LegResultDTO(false, 39, null, 24, 10, false, 7768, 48, 5965),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, 8242, null, null),
                    new LegResultDTO(false, 33, null, 1, 0, false, 8275, null, null),
                    new LegResultDTO(false, 102, null, 9, 23, false, 8377, null, null),
                    new LegResultDTO(false, 94, null, 27, 47, false, 8471, null, null),
                    new LegResultDTO(false, 7, null, 1, 0, false, 8478, null, null),
                    new LegResultDTO(false, 100, null, 2, 1, false, 8578, null, null),
                    new LegResultDTO(false, 4, null, 13, 1, false, 8582, null, null))),
            new ParticipantDTO(
                "Teresia Wällstedt",
                "Järfälla OK",
                null,
                LocalTime.of(11, 29, 0),
                "utgått",
                List.of(
                    new LegResultDTO(false, 32, null, 34, 17, false, 32, 34, 17),
                    new LegResultDTO(false, 27, null, 39, 13, false, 59, 35, 29),
                    new LegResultDTO(false, 112, null, 32, 61, false, 171, 33, 90),
                    new LegResultDTO(false, 1151, 476, 43, 883, false, 1322, 42, 954),
                    new LegResultDTO(false, 34, null, 46, 17, false, 1356, 43, 971),
                    new LegResultDTO(false, 118, null, 35, 81, false, 1474, 39, 1023),
                    new LegResultDTO(false, 429, 180, 42, 319, false, 1903, 41, 1291),
                    new LegResultDTO(false, 690, 325, 42, 566, false, 2593, 41, 1807),
                    new LegResultDTO(false, 33, null, 41, 16, false, 2626, 40, 1823),
                    new LegResultDTO(false, 62, null, 45, 33, false, 2688, 39, 1852),
                    new LegResultDTO(false, 383, null, 30, 215, false, 3071, 38, 2023),
                    new LegResultDTO(false, 21, null, 43, 11, false, 3092, 38, 2034),
                    new LegResultDTO(false, 951, 663, 49, 847, false, 4043, 45, 2789),
                    new LegResultDTO(false, 700, null, 34, 446, false, 4743, 42, 3211),
                    new LegResultDTO(false, 27, null, 39, 15, false, 4770, 42, 3219),
                    new LegResultDTO(false, 422, null, 29, 233, false, 5192, 41, 3428),
                    new LegResultDTO(false, 52, null, 45, 23, false, 5244, 41, 3441),
                    new LegResultDTO(false, 1857, 1598, 45, 1766, false, 7101, 43, 4996),
                    new LegResultDTO(false, 39, null, 22, 10, false, 7140, 43, 5005),
                    new LegResultDTO(false, 253, null, 12, 92, false, 7393, 43, 5097),
                    new LegResultDTO(false, 66, null, 48, 33, false, 7459, 43, 5115),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, 7513, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null))),
            new ParticipantDTO(
                "Ylva Kinnander",
                "Matteus SI",
                null,
                LocalTime.of(11, 32, 0),
                "diskv",
                List.of(
                    new LegResultDTO(false, 40, null, 44, 25, false, 40, 44, 25),
                    new LegResultDTO(false, 37, null, 47, 23, false, 77, 44, 47),
                    new LegResultDTO(false, 461, 346, 50, 410, false, 538, 51, 457),
                    new LegResultDTO(false, 917, null, 38, 649, false, 1455, 44, 1087),
                    new LegResultDTO(false, 30, null, 39, 13, false, 1485, 44, 1100),
                    new LegResultDTO(false, 102, null, 29, 65, false, 1587, 40, 1136),
                    new LegResultDTO(false, 1081, 837, 50, 971, false, 2668, 48, 2056),
                    new LegResultDTO(false, 995, 637, 48, 871, false, 3663, 49, 2877),
                    new LegResultDTO(false, 27, null, 28, 10, false, 3690, 49, 2887),
                    new LegResultDTO(false, 41, null, 25, 12, false, 3731, 49, 2895),
                    new LegResultDTO(false, 218, null, 8, 50, false, 3949, 47, 2901),
                    new LegResultDTO(false, 13, null, 7, 3, false, 3962, 47, 2904),
                    new LegResultDTO(false, 595, 313, 42, 491, false, 4557, 47, 3303),
                    new LegResultDTO(false, 767, null, 38, 513, false, 5324, 44, 3792),
                    new LegResultDTO(false, 18, null, 6, 6, false, 5342, 44, 3791),
                    new LegResultDTO(false, 1428, 1014, 49, 1239, false, 6770, 46, 5006),
                    new LegResultDTO(false, 37, null, 17, 8, false, 6807, 46, 5004),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, null, null, null),
                    new LegResultDTO(false, null, null, null, null, false, 7284, null, null),
                    new LegResultDTO(false, 33, null, 1, 0, false, 7317, null, null),
                    new LegResultDTO(false, 103, null, 10, 24, false, 7420, null, null),
                    new LegResultDTO(false, 90, null, 23, 43, false, 7510, null, null),
                    new LegResultDTO(false, 12, null, 26, 5, false, 7522, null, null),
                    new LegResultDTO(false, 99, null, 1, -1, false, 7621, null, null),
                    new LegResultDTO(false, 4, null, 13, 1, false, 7625, null, null))));

    return new TableDTO(legs, participants);
  }

  @Test
  void getTableParsesTableFromHtmlFile() throws IOException {
    int databaseId = 117124;
    int categoryId = 11;
    Document document = loadHtmlDocument("/winsplits/table.html");
    when(sessionService.getTableDocument(databaseId, categoryId)).thenReturn(document);

    TableDTO table = tableService.getTable(databaseId, categoryId);

    TableDTO expected = expectedTable();

    assertEquals(expected.legs(), table.legs());
    assertEquals(expected.participants().size(), table.participants().size());
    for (int i = 0; i < expected.participants().size(); i++) {
      assertEquals(expected.participants().get(i), table.participants().get(i));
    }
    verify(sessionService).getTableDocument(databaseId, categoryId);
  }

  @Test
  void getTableThrowsElementNotFoundExceptionWhenTableMissing() {
    int databaseId = 116786;
    int categoryId = 9;
    Document document = Jsoup.parse("<html><body><div>No table here</div></body></html>");
    when(sessionService.getTableDocument(databaseId, categoryId)).thenReturn(document);

    assertThrows(
        ElementNotFoundException.class, () -> tableService.getTable(databaseId, categoryId));
  }

  @Test
  void getTableThrowsElementNotFoundExceptionWhenTableIsEmpty() {
    int databaseId = 116786;
    int categoryId = 9;
    Document document = Jsoup.parse("<html><body><table></table></body></html>");
    when(sessionService.getTableDocument(databaseId, categoryId)).thenReturn(document);

    assertThrows(
        ElementNotFoundException.class, () -> tableService.getTable(databaseId, categoryId));
  }

  @Test
  void getTableParsesParticipantWhenRowEndsWithoutTrailingNameColumn() {
    String html =
        """
        <html><body><table><tbody>
          <tr><td>Header</td></tr>
          <tr><td></td><td>1-2 (44)</td><td></td><td></td></tr>
          <tr>
            <td>1</td><td>Test Löpare</td><td>10:00.00</td><td>1.00</td><td></td>
            <td>0.30</td><td>(1)</td>
          </tr>
          <tr>
            <td>Test OK</td>
            <td>0.30</td><td>(1)</td>
          </tr>
        </tbody></table></body></html>
        """;
    when(sessionService.getTableDocument(1, 2)).thenReturn(Jsoup.parse(html));

    TableDTO table = tableService.getTable(1, 2);

    assertEquals(1, table.participants().size());
    assertEquals(1, table.participants().getFirst().legResults().size());
  }

  @Test
  void getTableParsesEstimatedTimeFromTitleAttribute() {
    String html =
        """
        <html><body><table><tbody>
          <tr><td>Header</td></tr>
          <tr><td></td><td>1-2 (44)</td><td></td><td></td></tr>
          <tr>
            <td>1</td><td>Test Löpare</td><td>10:00.00</td><td>1.00</td><td></td>
            <td><a title="Uppskattad tid">0.30</a></td><td>(1)</td>
            <td>Test Löpare</td>
          </tr>
          <tr>
            <td>Test OK</td>
            <td><a title="+0.05 Uppskattad tid">0.30</a></td><td>(1)</td>
          </tr>
        </tbody></table></body></html>
        """;
    when(sessionService.getTableDocument(1, 2)).thenReturn(Jsoup.parse(html));

    TableDTO table = tableService.getTable(1, 2);

    LegResultDTO legResult = table.participants().getFirst().legResults().getFirst();
    assertTrue(legResult.estimatedLeg());
    assertTrue(legResult.estimatedTotal());
    assertEquals(5, legResult.totalDifference());
  }

  @Test
  void getTableThrowsIllegalStateExceptionWhenBothMistakeAndEstimatedTime() {
    String html =
        """
        <html><body><table><tbody>
          <tr><td>Header</td></tr>
          <tr><td></td><td>1-2 (44)</td><td></td><td></td></tr>
          <tr>
            <td>1</td><td>Test Löpare</td><td>10:00.00</td><td>1.00</td><td></td>
            <td><a title="Uppskattad tid Bommad tid: 0.10">0.30</a></td><td>(1)</td>
            <td>Test Löpare</td>
          </tr>
          <tr>
            <td>Test OK</td>
            <td>0.30</td><td>(1)</td>
          </tr>
        </tbody></table></body></html>
        """;
    when(sessionService.getTableDocument(1, 2)).thenReturn(Jsoup.parse(html));

    assertThrows(IllegalStateException.class, () -> tableService.getTable(1, 2));
  }

  @Test
  void getTableParsesDidNotStartParticipantWithMissingStartTime() {
    String html =
        """
        <html><body><table><tbody>
          <tr><td>Header</td></tr>
          <tr><td></td><td>1-2 (44)</td><td></td><td></td></tr>
          <tr>
            <td></td><td>Ej Startad</td><td>-</td><td>ej start</td><td></td>
            <td></td><td></td>
            <td>Ej Startad</td>
          </tr>
          <tr>
            <td>Test OK</td>
            <td></td><td></td>
          </tr>
        </tbody></table></body></html>
        """;
    when(sessionService.getTableDocument(1, 2)).thenReturn(Jsoup.parse(html));

    TableDTO table = tableService.getTable(1, 2);

    assertEquals(1, table.participants().size());
    ParticipantDTO dnsParticipant = table.participants().getFirst();
    assertEquals("Ej Startad", dnsParticipant.name());
    assertNull(dnsParticipant.position());
    assertNull(dnsParticipant.startTime());
    assertEquals("ej start", dnsParticipant.finishTime());
    assertTrue(dnsParticipant.didNotStart());
  }
}
