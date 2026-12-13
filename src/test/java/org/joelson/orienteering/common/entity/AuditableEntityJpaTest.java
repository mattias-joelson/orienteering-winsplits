package org.joelson.orienteering.common.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.persistence.autoconfigure.EntityScan;

@DataJpaTest(
    properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.test.database.replace=any"})
@EntityScan(basePackageClasses = AuditableEntityJpaTest.class)
class AuditableEntityJpaTest {

  @SpringBootConfiguration
  @EnableAutoConfiguration
  static class TestConfig {}

  @Entity
  @Table(name = "test_auditable_entity")
  static class TestEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    TestEntity() {}

    public Long getId() {
      return id;
    }

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }
  }

  @Autowired private TestEntityManager entityManager;

  @Test
  void persistSetsCreatedTimestampAutomatically() {
    TestEntity entity = new TestEntity();
    entity.setName("Initial");
    assertNull(entity.getCreated());

    LocalDateTime before = LocalDateTime.now();
    TestEntity saved = entityManager.persistAndFlush(entity);
    LocalDateTime after = LocalDateTime.now();

    assertNotNull(saved.getCreated());
    assertFalse(saved.getCreated().isBefore(before));
    assertFalse(saved.getCreated().isAfter(after));
  }

  @Test
  void updateDoesNotOverwriteCreatedTimestampInDatabase() {
    TestEntity entity = new TestEntity();
    entity.setName("Initial");
    TestEntity saved = entityManager.persistAndFlush(entity);
    entityManager.clear();

    // Read the actual timestamp stored in the database
    TestEntity persisted = entityManager.find(TestEntity.class, saved.getId());
    LocalDateTime originalCreated = persisted.getCreated();

    // Attempt to modify created in memory and update the entity
    persisted.setName("Updated");
    persisted.setCreated(originalCreated.plusDays(1));
    entityManager.flush();
    entityManager.clear();

    // Reload from the database to verify that updatable = false is respected
    TestEntity reloaded = entityManager.find(TestEntity.class, saved.getId());
    assertNotNull(reloaded);
    assertEquals("Updated", reloaded.getName());
    assertEquals(originalCreated, reloaded.getCreated());
  }
}
