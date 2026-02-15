package org.traderbot.live;

import org.traderbot.metrics.LiveMetrics;
import org.traderbot.logging.TradeLogger;
import org.traderbot.execution.PaperBroker;

public class LiveReporter {

    private final LiveMetrics metrics;
    private final TradeLogger logger;
    private final PaperBroker broker;
    private long lastReportTime = 0;

    public LiveReporter(LiveMetrics metrics, TradeLogger logger) {
        this(metrics, logger, null);
    }

    public LiveReporter(LiveMetrics metrics, TradeLogger logger, PaperBroker broker) {
        this.metrics = metrics;
        this.logger = logger;
        this.broker = broker;
    }

    public void maybeReport() {
        long now = System.currentTimeMillis();

        // report every 5 minutes
        if (now - lastReportTime < 5 * 60 * 1000) {
            return;
        }

        lastReportTime = now;

        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║     📊 LIVE TRADING STATUS 📊       ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println("💰 Balance              : $" + String.format("%.2f", metrics.getCurrentBalance()));
        System.out.println("📈 Trades Closed       : " + logger.getLogs().size());
        System.out.println("📉 Max Drawdown %      : " + String.format("%.2f%%", metrics.getMaxDrawdown()));

        if (broker != null) {
            System.out.println("✅ Win Count           : " + broker.getWinCount());
            System.out.println("❌ Loss Count          : " + broker.getLossCount());
            System.out.println("📊 Win Rate            : " + String.format("%.2f%%", broker.getWinRate()));
            System.out.println("💹 Total Profit/Loss   : $" + String.format("%.2f", broker.getTotalProfit()));
            System.out.println("📈 ROI                 : " + String.format("%.2f%%", broker.getReturnOnInvestment()));
        }
        System.out.println("══════════════════════════════════════\n");
    }
}
