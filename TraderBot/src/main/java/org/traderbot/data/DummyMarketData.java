package org.traderbot.data;

import org.traderbot.marketdata.Candle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class DummyMarketData {

    private DummyMarketData() {
        // utility class
    }

    public static List<Candle> generate() {
        List<Candle> candles = new ArrayList<>();
        Random random = new Random();

        double price = 100.0;
        long timestamp = System.currentTimeMillis();

        for (int i = 0; i < 500; i++) {
            double open = price;
            double change = (random.nextDouble() - 0.5) * 2;
            double close = open + change;
            double high = Math.max(open, close) + random.nextDouble();
            double low = Math.min(open, close) - random.nextDouble();
            double volume = 1000 + random.nextInt(500);

            candles.add(new Candle(
                    (double) timestamp,
                    open,
                    high,
                    low,
                    (long) close
            ));

            price = close;
            timestamp += 60_000; // 1 minute candles
        }

        return candles;
    }
}
