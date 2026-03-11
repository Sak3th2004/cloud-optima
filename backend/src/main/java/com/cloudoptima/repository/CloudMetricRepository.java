package com.cloudoptima.repository;

import com.cloudoptima.model.CloudMetric;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;

@Repository
public interface CloudMetricRepository extends MongoRepository<CloudMetric, String> {

    List<CloudMetric> findByResourceIdOrderByTimestampDesc(String resourceId);

    List<CloudMetric> findByResourceIdAndTimestampBetweenOrderByTimestampAsc(
            String resourceId, Instant start, Instant end);

    Page<CloudMetric> findByResourceIdContainingIgnoreCaseOrResourceTypeContainingIgnoreCase(
            String resourceId, String resourceType, Pageable pageable);

    long countByResourceId(String resourceId);

    List<CloudMetric> findTop100ByResourceIdOrderByTimestampDesc(String resourceId);

    List<CloudMetric> findByTimestampAfter(Instant timestamp);

    long countDistinctResourceIdBy();
}
