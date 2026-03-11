package com.cloudoptima.repository;

import com.cloudoptima.model.ScalingEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;

@Repository
public interface ScalingEventRepository extends JpaRepository<ScalingEvent, Long> {

    List<ScalingEvent> findByResourceIdOrderByExecutedAtDesc(String resourceId);

    long countByExecutedAtAfter(Instant after);

    List<ScalingEvent> findTop20ByOrderByExecutedAtDesc();
}
