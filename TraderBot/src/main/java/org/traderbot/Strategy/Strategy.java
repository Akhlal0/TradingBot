package org.traderbot.Strategy;

import org.traderbot.marketdata.Candle;
import org.traderbot.marketdata.TradeSignal;

import java.util.List;

public interface Strategy {
    TradeSignal evaluate(List<Candle> candles);
}
