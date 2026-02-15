package org.traderbot.metrics;

import java.util.ArrayList;
import java.util.List;

public class LiveMetrics {

    private final List<Double> equityCurve = new ArrayList<>();
    private double peak = Double.MIN_VALUE;
    private double maxDrawdown = 0.0;

    public void record(double balance) {
        equityCurve.add(balance);

        if (balance > peak) {
            peak = balance;
        }

        double drawdown = (peak - balance) / peak;
        maxDrawdown = Math.max(maxDrawdown, drawdown);
    }

    public double getMaxDrawdown() {
        return maxDrawdown * 100;
    }

    public double getCurrentBalance() {
        return equityCurve.isEmpty()
                ? 0
                : equityCurve.get(equityCurve.size() - 1);
    }

    public int getDataPoints() {
        return equityCurve.size();
    }
}
