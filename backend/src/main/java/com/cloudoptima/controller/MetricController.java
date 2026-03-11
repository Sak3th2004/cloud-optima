package com.cloudoptima.controller;

import com.cloudoptima.dto.ApiResponse;
import com.cloudoptima.dto.MetricIngestRequest;
import com.cloudoptima.model.*;
import com.cloudoptima.service.MetricService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MetricController {

    private final MetricService metricService;

    public MetricController(MetricService metricService) {
        this.metricService = metricService;
    }

    @PostMapping("/metrics/ingest")
    public ResponseEntity<ApiResponse<CloudMetric>> ingestMetric(@Valid @RequestBody MetricIngestRequest request) {
        CloudMetric saved = metricService.ingest(request);
        return ResponseEntity.ok(ApiResponse.ok("Metric ingested", saved));
    }

    @PostMapping("/metrics/simulate/{count}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> simulateLoad(@PathVariable int count) {
        if (count < 1 || count > 50000) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Count must be between 1 and 50000"));
        }
        Map<String, Object> result = metricService.simulateLoad(count);
        return ResponseEntity.ok(ApiResponse.ok("Load simulation completed", result));
    }

    @GetMapping("/metrics")
    public ResponseEntity<ApiResponse<Page<CloudMetric>>> getMetrics(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<CloudMetric> metrics = metricService.getMetrics(search,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp")));
        return ResponseEntity.ok(ApiResponse.ok("Metrics retrieved", metrics));
    }

    @GetMapping("/metrics/timeseries/{resourceId}")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getTimeSeries(
            @PathVariable String resourceId,
            @RequestParam(defaultValue = "50") int limit) {
        List<Map<String, Object>> data = metricService.getTimeSeriesData(resourceId, limit);
        return ResponseEntity.ok(ApiResponse.ok("Time series data", data));
    }

    @GetMapping("/metrics/resources")
    public ResponseEntity<ApiResponse<List<String>>> getResourceIds() {
        return ResponseEntity.ok(ApiResponse.ok("Resource IDs", metricService.getResourceIds()));
    }

    @GetMapping("/forecast/{resourceId}")
    public ResponseEntity<ApiResponse<ForecastResult>> getForecast(@PathVariable String resourceId) {
        ForecastResult forecast = metricService.getForecast(resourceId);
        return ResponseEntity.ok(ApiResponse.ok("Forecast generated", forecast));
    }

    @GetMapping("/scaling/{resourceId}")
    public ResponseEntity<ApiResponse<ScalingRecommendation>> getScalingRecommendation(
            @PathVariable String resourceId) {
        ScalingRecommendation rec = metricService.getRecommendation(resourceId);
        return ResponseEntity.ok(ApiResponse.ok("Scaling recommendation", rec));
    }

    @GetMapping("/cost/{resourceId}")
    public ResponseEntity<ApiResponse<CostAnalysis>> getCostAnalysis(@PathVariable String resourceId) {
        CostAnalysis analysis = metricService.getCostAnalysis(resourceId);
        return ResponseEntity.ok(ApiResponse.ok("Cost analysis", analysis));
    }

    @GetMapping("/vector/similar/{resourceId}")
    public ResponseEntity<ApiResponse<List<VectorSearchResult>>> findSimilarWorkloads(
            @PathVariable String resourceId,
            @RequestParam(defaultValue = "5") int topK) {
        List<VectorSearchResult> results = metricService.findSimilarWorkloads(resourceId, topK);
        return ResponseEntity.ok(ApiResponse.ok("Similar workloads found", results));
    }

    @GetMapping("/dashboard/summary")
    public ResponseEntity<ApiResponse<DashboardSummary>> getDashboardSummary() {
        DashboardSummary summary = metricService.getDashboardSummary();
        return ResponseEntity.ok(ApiResponse.ok("Dashboard summary", summary));
    }
}
