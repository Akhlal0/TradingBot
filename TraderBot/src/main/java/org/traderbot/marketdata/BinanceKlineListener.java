package org.traderbot.marketdata;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.traderbot.live.LiveTradingEngine;

import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;

public class BinanceKlineListener implements WebSocket.Listener {

    private final LiveTradingEngine engine;
    private final ObjectMapper mapper = new ObjectMapper();

    public BinanceKlineListener(LiveTradingEngine engine) {
        this.engine = engine;
    }

    @Override
    public CompletionStage<?> onText(WebSocket webSocket,
                                     CharSequence data,
                                     boolean last) {
        try {
            JsonNode root = mapper.readTree(data.toString());
            JsonNode kline = root.get("k");

            boolean isClosed = kline.get("x").asBoolean();
            if (!isClosed) {
                webSocket.request(1);
                return null;
            }

            Candle candle = new Candle(
                    kline.get("o").asDouble(),
                    kline.get("h").asDouble(),
                    kline.get("l").asDouble(),
                    kline.get("c").asDouble(),
                    kline.get("t").asLong(),
                    kline.get("v").asDouble()  // Add volume from Binance
            );

            engine.onNewCandle(candle);
            System.out.println(
                    "CANDLE CLOSED @ " + candle.getTimestamp() +
                            " CLOSE=" + candle.getClose()
            );

        } catch (Exception e) {
            e.printStackTrace();
        }

        webSocket.request(1);
        return null;
    }
}
