package org.traderbot.marketdata;

public class Candle {
    private final double open;
    private final double high;
    private final double low;
    private final double close;
    private final long timestamp;
    private final double volume;

    public Candle(double open, double high, double low, double close, long timestamp) {
        this(open, high, low, close, timestamp, 0);
    }

    public Candle(double open, double high, double low, double close, long timestamp, double volume) {
        this.open = open;
        this.high = high;
        this.low = low;
        this.close = close;
        this.timestamp = timestamp;
        this.volume = volume;
    }

    public double getOpen() {
        return open;
    }

    public double getHigh() {
        return high;
    }

    public double getLow() {
        return low;
    }

    public double getClose() {
        return close;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public double getVolume() {
        return volume;
    }
}
