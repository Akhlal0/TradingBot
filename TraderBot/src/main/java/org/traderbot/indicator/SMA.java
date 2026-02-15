package org.traderbot.indicator;

import org.traderbot.marketdata.Candle;

import java.util.List;

public class SMA implements Indicator {

    private final int period;

    public SMA(int period) {
        this.period = period;
    }

    @Override
    public double calculate(List<Candle> candles) {
        if (candles.size() < period) {
            throw new IllegalArgumentException("Not enough candles for SMA");
        }

        return candles.subList(candles.size() - period, candles.size())
                .stream()
                .mapToDouble(Candle::getClose)
                .average()
                .orElse(0.0);
    }

    public int getPeriod() {
        return period;
    }
}