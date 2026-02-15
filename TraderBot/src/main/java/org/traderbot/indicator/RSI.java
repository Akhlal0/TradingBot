package org.traderbot.indicator;

import org.traderbot.marketdata.Candle;

import java.util.List;

public class RSI implements Indicator {

    private final int period;

    public RSI(int period) {
        this.period = period;
    }

    @Override
    public double calculate(List<Candle> candles) {
        if (candles.size() <= period) {
            throw new IllegalArgumentException("Not enough candles for RSI");
        }

        double gains = 0;
        double losses = 0;

        for (int i = candles.size() - period; i < candles.size(); i++) {
            double change = candles.get(i).getClose()
                    - candles.get(i - 1).getClose();
            if (change > 0) gains += change;
            else losses -= change;
        }

        if (losses == 0) return 100;
        double rs = gains / losses;
        return 100 - (100 / (1 + rs));
    }
}