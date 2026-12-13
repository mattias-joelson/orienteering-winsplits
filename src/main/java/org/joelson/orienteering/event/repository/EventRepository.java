package org.joelson.orienteering.event.repository;

import org.joelson.orienteering.event.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<EventEntity, Integer> {}
