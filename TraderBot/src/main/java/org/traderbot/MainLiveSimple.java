package org.traderbot;

import org.traderbot.execution.PaperBroker;
import org.traderbot.live.LiveReporter;
import org.traderbot.live.LiveTradingEngine;
import org.traderbot.logging.TradeLogger;
import org.traderbot.marketdata.BinanceKlineListener;
import org.traderbot.Strategy.SimpleMovingAverageStrategy;
import org.traderbot.Strategy.Strategy;
import org.traderbot.metrics.LiveMetrics;
import org.traderbot.risk.RiskManager;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import java.net.URI;
import java.net.http.HttpClient;

/**
 * Simple MA Crossover Trading Bot - More aggressive, faster signals
 */
public class MainLiveSimple {

    public static void main(String[] args) throws InterruptedException {

        double initialBalance = 10000.0;  // $10,000 starting capital

        // Simple strategy - just SMA crossover, no RSI confirmation
        Strategy strategy = new SimpleMovingAverageStrategy(3, 7);

        TradeLogger tradeLogger = new TradeLogger();
        LiveMetrics metrics = new LiveMetrics();

        // Aggressive risk settings for better signal catching
        RiskManager riskManager = new RiskManager(0.10, 0.15, 10, 3.0);

        PaperBroker broker = new PaperBroker(tradeLogger, initialBalance, metrics, riskManager);

        LiveReporter reporter = new LiveReporter(metrics, tradeLogger, broker);

        LiveTradingEngine engine = new LiveTradingEngine(strategy, broker, reporter);

        HttpClient client = HttpClient.newHttpClient();

        CountDownLatch latch = new CountDownLatch(1);

        client.newWebSocketBuilder()
                .buildAsync(
                        URI.create("wss://stream.binance.com:9443/ws/btcusdt@kline_1m"),
                        new BinanceKlineListener(engine)
                );

        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║  ✅ SIMPLE MA BOT - Live Trading      ║");
        System.out.println("║  Initial Balance: $" + String.format("%.0f", initialBalance) + "          ║");
        System.out.println("║  Strategy: Simple MA Crossover (3/7)   ║");
        System.out.println("║  Risk: 10% per trade | Max Positions: 10║");
        System.out.println("║  ⏳ Warmup: 50 candles (~50 minutes)    ║");
        System.out.println("║  ⏳ Waiting for BTC data on 1m candles ║");
        System.out.println("╚════════════════════════════════════════╝\n");

        // Wait for 30 minutes
        latch.await(30, TimeUnit.MINUTES);

        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║  ⛔ Trading Session Ended             ║");
        System.out.println("║  Final Balance: $" + String.format("%.2f", broker.getBalance()) + "             ║");
        System.out.println("║  Total Trades: " + tradeLogger.getLogs().size() + "                      ║");
        System.out.println("║  Win Rate: " + String.format("%.1f%%", broker.getWinRate()) + "                      ║");
        System.out.println("║  ROI: " + String.format("%.2f%%", broker.getReturnOnInvestment()) + "                          ║");
        System.out.println("╚════════════════════════════════════════╝");
    }
}

