package org.traderbot.execution;

import org.traderbot.marketdata.Trade;
import org.traderbot.marketdata.TradeSignal;
import org.traderbot.logging.TradeLog;
import org.traderbot.logging.TradeLogger;
import org.traderbot.metrics.LiveMetrics;
import org.traderbot.risk.RiskManager;

import java.util.ArrayList;
import java.util.List;

public class PaperBroker {

    private static final double BROKERAGE_RATE = 0.001; // 0.1%
    private static final double SLIPPAGE_RATE  = 0.0005; // 0.05%
    private static final double STOP_LOSS_PCT  = 0.005;  // 0.5% (reduced from 2% for high-priced assets)
    private static final double TAKE_PROFIT_PCT = 0.01;  // 1% take profit

    private final TradeLogger tradeLogger;
    private double balance;
    private double initialBalance;
    private Position position;
    private final LiveMetrics metrics;
    private final List<Trade> trades = new ArrayList<>();
    private final RiskManager riskManager;
    private int winCount = 0;
    private int lossCount = 0;
    private double totalProfit = 0;

    public PaperBroker(TradeLogger tradeLogger,
                       double initialBalance,
                       LiveMetrics metrics) {
        this(tradeLogger, initialBalance, metrics, new RiskManager(0.02, 0.05, 3, 2.0));
    }

    public PaperBroker(TradeLogger tradeLogger,
                       double initialBalance,
                       LiveMetrics metrics,
                       RiskManager riskManager) {
        this.tradeLogger = tradeLogger;
        this.balance = initialBalance;
        this.initialBalance = initialBalance;
        this.metrics = metrics;
        this.riskManager = riskManager;
        metrics.record(balance);
    }

    public void onPrice(double currentPrice) {
        if (position != null) {
            // Check stop loss
            if (currentPrice <= position.getStopLossPrice()) {
                exitPosition(currentPrice, "STOP_LOSS");
                return;
            }

            // Check take profit
            if (currentPrice >= position.getTakeProfitPrice()) {
                exitPosition(currentPrice, "TAKE_PROFIT");
                return;
            }
        }
    }

    public void execute(Trade trade) {
        if (trade.getSignal() == TradeSignal.BUY && position == null) {
            System.out.println("📍 BUY signal received, executing...");
            executeBuy(trade);
        }
        else if (trade.getSignal() == TradeSignal.SELL && position != null) {
            System.out.println("📍 SELL signal received, executing...");
            exitPosition(trade.getPrice(), "STRATEGY_EXIT");
        }
        else if (trade.getSignal() == TradeSignal.BUY && position != null) {
            System.out.println("⚠️ BUY signal ignored: already in position");
        }
        else if (trade.getSignal() == TradeSignal.SELL && position == null) {
            System.out.println("⚠️ SELL signal ignored: no open position");
        }
    }

    private void executeBuy(Trade trade) {
        double entryPrice = applySlippage(trade.getPrice());
        double stopLossPrice = entryPrice * (1 - STOP_LOSS_PCT);
        double takeProfitPrice = entryPrice * (1 + TAKE_PROFIT_PCT);

        double stopLossDistance = entryPrice - stopLossPrice;

        System.out.println("  Entry: " + entryPrice + ", SL: " + stopLossPrice + ", SL Distance: " + stopLossDistance);

        if (stopLossDistance <= 0) {
            System.out.println("  ❌ Invalid stop loss distance");
            return;
        }

        // Risk management check
        if (!riskManager.allowTrade(balance, stopLossDistance, 0)) {
            System.out.println("  ❌ Risk manager rejected trade");
            return;
        }

        double quantity = riskManager.calculatePositionSize(balance, stopLossDistance);

        System.out.println("  Calculated quantity: " + quantity);

        if (quantity <= 0) {
            System.out.println("  ❌ Invalid position size");
            return;
        }

        double brokerageCost = entryPrice * quantity * BROKERAGE_RATE;

        System.out.println("  Brokerage cost: " + brokerageCost + ", Balance: " + balance);

        if (brokerageCost > balance) {
            System.out.println("  ❌ Insufficient balance for trade");
            return;
        }

        balance -= brokerageCost;
        position = new Position(entryPrice, stopLossPrice, quantity, takeProfitPrice);
        riskManager.incrementOpenPositions();

        System.out.println("  ✅ BUY EXECUTED - Entry: " + entryPrice + ", Qty: " + quantity +
                         ", SL: " + stopLossPrice + ", TP: " + takeProfitPrice);
        trades.add(trade);
    }

    private void exitPosition(double price, String reason) {
        if (position == null) return;

        double exitPrice = applySlippage(price);
        double pnl = (exitPrice - position.getEntryPrice()) * position.getQuantity();

        double brokerageCost = exitPrice * position.getQuantity() * BROKERAGE_RATE;

        balance += pnl;
        balance -= brokerageCost;

        double netPnl = pnl - brokerageCost;

        // Track statistics
        if (netPnl > 0) {
            winCount++;
            totalProfit += netPnl;
        } else {
            lossCount++;
            totalProfit += netPnl;
            riskManager.recordTradeLoss(netPnl);
        }

        // Log the trade
        TradeLog log = new TradeLog(
                System.currentTimeMillis(),
                position.getEntryPrice(),
                exitPrice,
                position.getQuantity(),
                netPnl,
                reason
        );

        tradeLogger.log(log);
        metrics.record(balance);

        System.out.println("🏁 EXIT - " + reason + " | Price: " + exitPrice + " | P&L: " + netPnl);

        riskManager.decrementOpenPositions();
        position = null;
    }

    private double applySlippage(double price) {
        return price * (1 + SLIPPAGE_RATE);
    }

    public double getBalance() {
        return balance;
    }

    public List<Trade> getTrades() {
        return trades;
    }

    public Position getCurrentPosition() {
        return position;
    }

    public int getWinCount() {
        return winCount;
    }

    public int getLossCount() {
        return lossCount;
    }

    public double getWinRate() {
        int totalTrades = winCount + lossCount;
        return totalTrades == 0 ? 0 : (double) winCount / totalTrades * 100;
    }

    public double getTotalProfit() {
        return totalProfit;
    }

    public double getReturnOnInvestment() {
        return (balance - initialBalance) / initialBalance * 100;
    }
}