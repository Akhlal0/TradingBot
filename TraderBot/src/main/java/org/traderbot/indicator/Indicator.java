package org.traderbot.indicator;
import org.traderbot.marketdata.Candle;

import java.util.List;

public interface Indicator {
    double calculate(List<Candle> candles);
}