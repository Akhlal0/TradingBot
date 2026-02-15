package org.traderbot.marketdata;

public class Trade {

    private final TradeSignal signal;
    private final double price;
    private final long timestamp;

    public Trade(TradeSignal signal, double price, long timestamp) {
        this.signal = signal;
        this.price = price;
        this.timestamp = timestamp;
    }

    public TradeSignal getSignal() {
        return signal;
    }

    public double getPrice() {
        return price;
    }

    public long getTimestamp() {
        return timestamp;
    }
}