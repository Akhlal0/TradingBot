package org.traderbot.live;

import org.traderbot.execution.PaperBroker;
import org.traderbot.marketdata.Candle;
import org.traderbot.Strategy.Strategy;
import org.traderbot.marketdata.Trade;
import org.traderbot.marketdata.TradeSignal;

import java.util.ArrayList;
import java.util.List;

public class LiveTradingEngine {

    private final Strategy strategy;
    private final PaperBroker broker;
    private final List<Candle> candles = new ArrayList<>();
    private final LiveReporter reporter;
    public LiveTradingEngine(Strategy strategy, PaperBroker broker, LiveReporter reporter) {
        this.strategy = strategy;
        this.broker = broker;
        this.reporter = reporter;
    }

    public void onNewCandle(Candle candle) {

        candles.add(candle);

        broker.onPrice(candle.getClose()); // stop-loss & take-profit check

        // Keep warmup session at 50 candles for better indicator accuracy
        if (candles.size() < 50) {
            System.out.println("⏳ Warming up: " + candles.size() + "/50 candles");
            return;
        }

        TradeSignal signal = strategy.evaluate(candles);
        System.out.println("📊 Candles size = " + candles.size());

        if (signal != TradeSignal.HOLD) {
            broker.execute(new Trade(
                    signal,
                    candle.getClose(),
                    candle.getTimestamp()
            ));
        }
        reporter.maybeReport();
    }

}
