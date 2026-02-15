package org.traderbot.backtest;

import org.traderbot.Strategy.Strategy;
import org.traderbot.execution.PaperBroker;
import org.traderbot.logging.TradeLogger;
import org.traderbot.marketdata.Candle;
import org.traderbot.marketdata.Trade;
import org.traderbot.marketdata.TradeSignal;
import org.traderbot.metrics.LiveMetrics;

import java.util.List;

public class BacktestEngine {

    public BacktestResult run(
            List<Candle> candles,
            Strategy strategy,
            double initialBalance) {


        LiveMetrics metrics = new LiveMetrics();
        TradeLogger tradeLogger = new TradeLogger();

        PaperBroker broker =
                new PaperBroker(tradeLogger, 1000, metrics);



        for (int i = 50; i < candles.size(); i++) {

            Candle current = candles.get(i);
            broker.onPrice(current.getClose()); // ✅ stop‑loss check

            List<Candle> slice = candles.subList(0, i);
            TradeSignal signal = strategy.evaluate(slice);

            if (signal != TradeSignal.HOLD) {
                broker.execute(new Trade(
                        signal,
                        current.getClose(),
                        current.getTimestamp()
                ));
            }
        }
        System.out.println("Logged Trades: " + tradeLogger.getLogs().size());
        return new BacktestResult(
                broker.getBalance(),
                broker.getTrades().size()
        );
    }
}
