package org.joelson.orienteering.common.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class AuditableEntityTest {

  private static class TestAuditableEntity extends AuditableEntity {
    TestAuditableEntity() {
      super();
    }

    TestAuditableEntity(LocalDateTime created) {
      super(created);
    }
  }

  @Test
  void onCreateSetsCreatedTimestamp() {
    TestAuditableEntity entity = new TestAuditableEntity();
    assertNull(entity.getCreated());

    LocalDateTime before = LocalDateTime.now();
    entity.onCreate();
    LocalDateTime after = LocalDateTime.now();

    assertNotNull(entity.getCreated());
    assertFalse(entity.getCreated().isBefore(before));
    assertFalse(entity.getCreated().isAfter(after));
  }

  @Test
  void constructorsAndAccessorsWork() {
    LocalDateTime timestamp = LocalDateTime.of(2026, 12, 25, 8, 30, 0);
    TestAuditableEntity entity = new TestAuditableEntity(timestamp);
    assertEquals(timestamp, entity.getCreated());

    LocalDateTime updatedTimestamp = LocalDateTime.of(2026, 12, 25, 9, 0, 0);
    entity.setCreated(updatedTimestamp);
    assertEquals(updatedTimestamp, entity.getCreated());
  }
}
