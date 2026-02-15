package org.traderbot.logging;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TradeLogger {

    private final List<TradeLog> logs = new ArrayList<>();

    public void log(TradeLog log) {
        logs.add(log);
    }

    public List<TradeLog> getLogs() {
        return Collections.unmodifiableList(logs);
    }
}
