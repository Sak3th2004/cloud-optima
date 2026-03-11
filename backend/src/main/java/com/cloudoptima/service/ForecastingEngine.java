package com.cloudoptima.service;

import com.cloudoptima.model.CloudMetric;
import com.cloudoptima.model.ForecastResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ForecastingEngine {

    private static final Logger log = LoggerFactory.getLogger(ForecastingEngine.class);
    private static final double EMA_ALPHA = 0.3;
    private static final double EMA_WEIGHT = 0.35;
    private static final double LR_WEIGHT = 0.35;
    private static final double LSTM_WEIGHT = 0.30;

    public ForecastResult forecast(String resourceId, List<CloudMetric> history) {
        if (history.isEmpty()) {
            return buildEmptyForecast(resourceId);
        }

        double[] cpuValues = history.stream().mapToDouble(CloudMetric::getCpuUtilization).toArray();
        double[] memValues = history.stream().mapToDouble(CloudMetric::getMemoryUtilization).toArray();

        double emaCpu = computeEMA(cpuValues);
        double emaMem = computeEMA(memValues);

        double lrCpu = computeLinearRegression(cpuValues);
        double lrMem = computeLinearRegression(memValues);

        double lstmCpu = computeLSTMTrend(cpuValues);
        double lstmMem = computeLSTMTrend(memValues);

        double predictedCpu = clamp(EMA_WEIGHT * emaCpu + LR_WEIGHT * lrCpu + LSTM_WEIGHT * lstmCpu);
        double predictedMem = clamp(EMA_WEIGHT * emaMem + LR_WEIGHT * lrMem + LSTM_WEIGHT * lstmMem);

        double confidence = computeConfidence(cpuValues, memValues, history.size());

        ForecastResult result = new ForecastResult();
        result.setResourceId(resourceId);
        result.setPredictedCpu(round(predictedCpu));
        result.setPredictedMemory(round(predictedMem));
        result.setEmaComponent(round(emaCpu));
        result.setLinearRegressionComponent(round(lrCpu));
        result.setLstmTrendComponent(round(lstmCpu));
        result.setConfidenceScore(round(confidence));
        result.setForecastHorizon("next-30-minutes");

        log.info("Forecast for {}: CPU={}, Memory={}, Confidence={}",
                resourceId, result.getPredictedCpu(), result.getPredictedMemory(), confidence);

        return result;
    }

    double computeEMA(double[] values) {
        if (values.length == 0) return 0;
        double ema = values[0];
        for (int i = 1; i < values.length; i++) {
            ema = EMA_ALPHA * values[i] + (1 - EMA_ALPHA) * ema;
        }
        return ema;
    }

    double computeLinearRegression(double[] values) {
        int n = values.length;
        if (n < 2) return values.length == 1 ? values[0] : 0;

        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < n; i++) {
            sumX += i;
            sumY += values[i];
            sumXY += i * values[i];
            sumX2 += (double) i * i;
        }

        double denominator = n * sumX2 - sumX * sumX;
        if (Math.abs(denominator) < 1e-10) return sumY / n;

        double slope = (n * sumXY - sumX * sumY) / denominator;
        double intercept = (sumY - slope * sumX) / n;

        return slope * n + intercept;
    }

    double computeLSTMTrend(double[] values) {
        if (values.length < 3) return values.length > 0 ? values[values.length - 1] : 0;

        int windowSize = Math.min(10, values.length);
        double[] recent = new double[windowSize];
        System.arraycopy(values, values.length - windowSize, recent, 0, windowSize);

        double cellState = recent[0];
        double hiddenState = recent[0];
        double forgetBias = 0.7;
        double inputBias = 0.3;

        for (int i = 1; i < recent.length; i++) {
            double input = recent[i];
            double forgetGate = sigmoid(forgetBias * (input - hiddenState));
            double inputGate = sigmoid(inputBias * input);
            double candidateState = Math.tanh(input * 0.5 + hiddenState * 0.5);

            cellState = forgetGate * cellState + inputGate * candidateState;
            double outputGate = sigmoid(0.5 * input);
            hiddenState = outputGate * Math.tanh(cellState);
        }

        double trend = hiddenState;
        double momentum = (recent[recent.length - 1] - recent[0]) / recent.length;
        trend += momentum * 2;

        return trend;
    }

    private double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-x));
    }

    private double computeConfidence(double[] cpuValues, double[] memValues, int sampleSize) {
        double sizeScore = Math.min(sampleSize / 50.0, 1.0) * 40;
        double cpuStability = (1 - normalizedStdDev(cpuValues)) * 30;
        double memStability = (1 - normalizedStdDev(memValues)) * 30;
        return clamp(sizeScore + cpuStability + memStability);
    }

    private double normalizedStdDev(double[] values) {
        if (values.length < 2) return 0;
        double mean = 0;
        for (double v : values) mean += v;
        mean /= values.length;
        if (mean == 0) return 0;

        double sumSqDiff = 0;
        for (double v : values) sumSqDiff += (v - mean) * (v - mean);
        return Math.sqrt(sumSqDiff / values.length) / mean;
    }

    private double clamp(double value) {
        return Math.max(0, Math.min(100, value));
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private ForecastResult buildEmptyForecast(String resourceId) {
        ForecastResult result = new ForecastResult();
        result.setResourceId(resourceId);
        result.setConfidenceScore(0);
        result.setForecastHorizon("insufficient-data");
        return result;
    }
}
