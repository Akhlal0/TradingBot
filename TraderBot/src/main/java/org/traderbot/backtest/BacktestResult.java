package org.traderbot.backtest;

public class BacktestResult {

    private final double finalBalance;
    private final int totalTrades;

    public BacktestResult(double finalBalance, int totalTrades) {
        this.finalBalance = finalBalance;
        this.totalTrades = totalTrades;
    }

    public double getFinalBalance() { return finalBalance; }
    public int getTotalTrades() { return totalTrades; }
}
