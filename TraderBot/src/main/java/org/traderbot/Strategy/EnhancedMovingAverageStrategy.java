package org.traderbot.Strategy;

import org.traderbot.indicator.SMA;
import org.traderbot.indicator.RSI;
import org.traderbot.marketdata.Candle;
import org.traderbot.marketdata.TradeSignal;

import java.util.List;

public class EnhancedMovingAverageStrategy implements Strategy {

    private final SMA fast;
    private final SMA slow;
    private final RSI rsi;
    private final double rsiOverbought;
    private final double rsiOversold;
    private TradeSignal lastSignal = TradeSignal.HOLD;

    public EnhancedMovingAverageStrategy(int fastPeriod, int slowPeriod, int rsiPeriod) {
        this.fast = new SMA(fastPeriod);
        this.slow = new SMA(slowPeriod);
        this.rsi = new RSI(rsiPeriod);
        this.rsiOverbought = 70;
        this.rsiOversold = 30;
    }

    @Override
    public TradeSignal evaluate(List<Candle> candles) {
        if (candles.size() < slow.getPeriod()) {
            return TradeSignal.HOLD;
        }

        double fastSma = fast.calculate(candles);
        double slowSma = slow.calculate(candles);
        double currentRsi;

        try {
            currentRsi = rsi.calculate(candles);
        } catch (IllegalArgumentException e) {
            System.out.println("⚠️ RSI calculation error: not enough candles yet");
            return TradeSignal.HOLD;
        }

        System.out.println("📈 FastSMA=" + String.format("%.2f", fastSma) +
                         " | SlowSMA=" + String.format("%.2f", slowSma) +
                         " | RSI=" + String.format("%.2f", currentRsi));

        // BUY Signal: Fast MA > Slow MA, RSI not overbought
        if (fastSma > slowSma && currentRsi < rsiOverbought && lastSignal != TradeSignal.BUY) {
            System.out.println("🟢 BUY SIGNAL GENERATED!");
            lastSignal = TradeSignal.BUY;
            return TradeSignal.BUY;
        }

        // SELL Signal: Fast MA < Slow MA, RSI not oversold
        else if (fastSma < slowSma && currentRsi > rsiOversold && lastSignal != TradeSignal.SELL) {
            System.out.println("🔴 SELL SIGNAL GENERATED!");
            lastSignal = TradeSignal.SELL;
            return TradeSignal.SELL;
        }

        return TradeSignal.HOLD;
    }
}

