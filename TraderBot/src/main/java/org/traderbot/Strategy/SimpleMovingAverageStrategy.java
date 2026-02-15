package org.traderbot.Strategy;

import org.traderbot.indicator.SMA;
import org.traderbot.marketdata.Candle;
import org.traderbot.marketdata.TradeSignal;

import java.util.List;

/**
 * Simple Moving Average Crossover Strategy - No RSI, just pure SMA
 * Fast MA crossover above Slow MA = BUY
 * Fast MA crossover below Slow MA = SELL
 */
public class SimpleMovingAverageStrategy implements Strategy {

    private final SMA fast;
    private final SMA slow;
    private TradeSignal lastSignal = TradeSignal.HOLD;
    private double prevFastSma = 0;
    private double prevSlowSma = 0;

    public SimpleMovingAverageStrategy(int fastPeriod, int slowPeriod) {
        this.fast = new SMA(fastPeriod);
        this.slow = new SMA(slowPeriod);
    }

    @Override
    public TradeSignal evaluate(List<Candle> candles) {
        if (candles.size() < slow.getPeriod()) {
            return TradeSignal.HOLD;
        }

        double fastSma = fast.calculate(candles);
        double slowSma = slow.calculate(candles);

        System.out.println("📈 FastSMA=" + String.format("%.2f", fastSma) +
                         " | SlowSMA=" + String.format("%.2f", slowSma) +
                         " | Diff=" + String.format("%.2f", fastSma - slowSma));

        TradeSignal signal = TradeSignal.HOLD;

        // BUY Signal: Fast MA > Slow MA (crossover or sustained above)
        if (fastSma > slowSma && lastSignal != TradeSignal.BUY) {
            System.out.println("🟢 BUY SIGNAL! FastSMA (" + String.format("%.2f", fastSma) +
                             ") > SlowSMA (" + String.format("%.2f", slowSma) + ")");
            lastSignal = TradeSignal.BUY;
            signal = TradeSignal.BUY;
        }

        // SELL Signal: Fast MA < Slow MA (crossover or sustained below)
        else if (fastSma < slowSma && lastSignal != TradeSignal.SELL) {
            System.out.println("🔴 SELL SIGNAL! FastSMA (" + String.format("%.2f", fastSma) +
                             ") < SlowSMA (" + String.format("%.2f", slowSma) + ")");
            lastSignal = TradeSignal.SELL;
            signal = TradeSignal.SELL;
        }

        prevFastSma = fastSma;
        prevSlowSma = slowSma;

        return signal;
    }
}

