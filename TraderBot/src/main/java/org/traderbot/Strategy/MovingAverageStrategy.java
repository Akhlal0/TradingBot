package org.traderbot.Strategy;
import org.traderbot.indicator.SMA;
import org.traderbot.marketdata.Candle;
import org.traderbot.marketdata.TradeSignal;

import java.util.List;

public class MovingAverageStrategy implements Strategy {

    private final SMA fast;
    private final SMA slow;

    public MovingAverageStrategy(int fastPeriod, int slowPeriod) {
        this.fast = new SMA(fastPeriod);
        this.slow = new SMA(slowPeriod);
    }

    @Override
    public TradeSignal evaluate(List<Candle> candles) {
        double fastSma = fast.calculate(candles);
        double slowSma = slow.calculate(candles);

        if (fastSma > slowSma) {
            return TradeSignal.BUY;
        } else if (fastSma < slowSma) {
            return TradeSignal.SELL;
        }
        return TradeSignal.HOLD;
    }
}
