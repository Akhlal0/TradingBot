package org.traderbot.logging;

public class TradeLog {

    private final long timestamp;
    private final double entryPrice;
    private final double exitPrice;
    private final double quantity;
    private final double pnl;
    private final String exitReason;

    public TradeLog(long timestamp,
                    double entryPrice,
                    double exitPrice,
                    double quantity,
                    double pnl,
                    String exitReason) {
        this.timestamp = timestamp;
        this.entryPrice = entryPrice;
        this.exitPrice = exitPrice;
        this.quantity = quantity;
        this.pnl = pnl;
        this.exitReason = exitReason;
    }
}
