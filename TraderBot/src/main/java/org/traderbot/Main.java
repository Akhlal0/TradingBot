package org.traderbot;

import org.traderbot.Strategy.MovingAverageStrategy;
import org.traderbot.Strategy.Strategy;
import org.traderbot.backtest.BacktestEngine;
import org.traderbot.backtest.BacktestResult;
import org.traderbot.data.DummyMarketData;
import org.traderbot.marketdata.Candle;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        List<Candle> historicalData = DummyMarketData.generate();

        Strategy strategy = new MovingAverageStrategy(20, 50);
        BacktestEngine engine = new BacktestEngine();

        BacktestResult result =
                engine.run(historicalData, strategy, 1000);

        System.out.println("Final Balance: " + result.getFinalBalance());
        System.out.println("Total Trades: " + result.getTotalTrades());

    }
}

