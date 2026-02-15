package org.traderbot.risk;

public class RiskManager {

    private final double maxRiskPerTrade;     // e.g. 0.02 = 2%
    private final double maxDailyLossPercent; // e.g. 0.05 = 5% daily loss limit
    private final int maxConcurrentPositions;
    private final double maxLeverageRatio;

    private double dailyLossAccumulated = 0;
    private int openPositions = 0;

    public RiskManager(double maxRiskPerTrade) {
        this(maxRiskPerTrade, 0.05, 3, 2.0);
    }

    public RiskManager(double maxRiskPerTrade, double maxDailyLossPercent,
                      int maxConcurrentPositions, double maxLeverageRatio) {
        this.maxRiskPerTrade = maxRiskPerTrade;
        this.maxDailyLossPercent = maxDailyLossPercent;
        this.maxConcurrentPositions = maxConcurrentPositions;
        this.maxLeverageRatio = maxLeverageRatio;
    }

    public boolean allowTrade(double accountBalance, double stopLossDistance, double currentPnL) {
        // Check daily loss limit
        if (dailyLossAccumulated + currentPnL < -accountBalance * maxDailyLossPercent) {
            System.out.println("⛔ Daily loss limit reached!");
            return false;
        }

        // Check max concurrent positions
        if (openPositions >= maxConcurrentPositions) {
            System.out.println("⛔ Max concurrent positions reached!");
            return false;
        }

        // Calculate actual risk amount (2% of balance / stopLossDistance)
        // This is the correct way to calculate position size for crypto
        double riskAmount = accountBalance * maxRiskPerTrade;
        double maxAllowedStopLossDistance = riskAmount; // We can have any stop loss as long as position size is correct

        // The real check is in calculatePositionSize - if quantity would be too small, reject
        double potentialQuantity = riskAmount / stopLossDistance;
        if (potentialQuantity < 0.001) { // Reject if position is too small
            System.out.println("⛔ Position size too small!");
            return false;
        }

        return true;
    }

    public double calculatePositionSize(double accountBalance, double stopLossDistance) {
        if (stopLossDistance <= 0) return 0;

        double riskAmount = accountBalance * maxRiskPerTrade;
        return riskAmount / stopLossDistance;
    }

    public void recordTradeLoss(double loss) {
        dailyLossAccumulated += loss;
    }

    public void incrementOpenPositions() {
        openPositions++;
    }

    public void decrementOpenPositions() {
        openPositions = Math.max(0, openPositions - 1);
    }

    public void resetDailyMetrics() {
        dailyLossAccumulated = 0;
        openPositions = 0;
    }

    public int getOpenPositions() {
        return openPositions;
    }

    public double getDailyLossAccumulated() {
        return dailyLossAccumulated;
    }
}
