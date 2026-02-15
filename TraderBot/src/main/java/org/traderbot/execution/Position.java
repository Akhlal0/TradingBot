package org.traderbot.execution;

public class Position {

    private final double entryPrice;
    private final double stopLossPrice;
    private final double quantity;
    private final double takeProfitPrice;

    public Position(double entryPrice, double stopLossPrice, double quantity) {
        this(entryPrice, stopLossPrice, quantity, Double.MAX_VALUE);
    }

    public Position(double entryPrice, double stopLossPrice, double quantity, double takeProfitPrice) {
        this.entryPrice = entryPrice;
        this.stopLossPrice = stopLossPrice;
        this.quantity = quantity;
        this.takeProfitPrice = takeProfitPrice;
    }

    public double getEntryPrice() {
        return entryPrice;
    }

    public double getStopLossPrice() {
        return stopLossPrice;
    }

    public double getQuantity() {
        return quantity;
    }

    public double getTakeProfitPrice() {
        return takeProfitPrice;
    }
}