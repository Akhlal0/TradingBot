package org.traderbot;

import org.traderbot.execution.PaperBroker;
import org.traderbot.live.LiveReporter;
import org.traderbot.live.LiveTradingEngine;
import org.traderbot.logging.TradeLogger;
import org.traderbot.marketdata.BinanceKlineListener;
import org.traderbot.Strategy.EnhancedMovingAverageStrategy;
import org.traderbot.Strategy.Strategy;
import org.traderbot.metrics.LiveMetrics;
import org.traderbot.risk.RiskManager;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import java.net.URI;
import java.net.http.HttpClient;

public class MainLive {

    public static void main(String[] args) throws InterruptedException {

        double initialBalance = 10000.0;  // Increased from 1000 for crypto trading

        // ✨ Enhanced strategy with RSI confirmation and volume analysis
        Strategy strategy = new EnhancedMovingAverageStrategy(5, 10, 14);

        TradeLogger tradeLogger = new TradeLogger();
        LiveMetrics metrics = new LiveMetrics();

        // ✨ Enhanced risk manager: 5% risk per trade, 10% daily loss limit, 5 concurrent positions
        RiskManager riskManager = new RiskManager(0.05, 0.10, 5, 2.0);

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

        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║  ✅ Live BTC Paper Trading Started   ║");
        System.out.println("║  Initial Balance: $" + String.format("%.0f", initialBalance) + "          ║");
        System.out.println("║  Strategy: Enhanced Moving Average     ║");
        System.out.println("║  Risk: 5% per trade | Max Drawdown: 10%║");
        System.out.println("║  ⏳ Warmup: 50 candles (~50 minutes)    ║");
        System.out.println("║  ⏳ Waiting for live BTC data...       ║");
        System.out.println("╚════════════════════════════════════════╝\n");

        // ✨ Wait for 30 minutes then exit (can be adjusted)
        latch.await(30, TimeUnit.MINUTES);

        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║  ⛔ Trading Session Ended             ║");
        System.out.println("║  Final Balance: $" + String.format("%.2f", broker.getBalance()) + "              ║");
        System.out.println("║  Total Trades: " + tradeLogger.getLogs().size() + "                      ║");
        System.out.println("║  ROI: " + String.format("%.2f%%", broker.getReturnOnInvestment()) + "                          ║");
        System.out.println("╚════════════════════════════════════════╝");
    }
}
