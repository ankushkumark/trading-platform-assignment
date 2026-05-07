package com.trading.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.logging.Logger;

@Service
public class WebSocketManager {

    private static final Logger logger =
            Logger.getLogger(WebSocketManager.class.getName());

    private static final String WS_URL =
            "wss://edforex138.acttrader.com/charts/ws";

    private boolean isConnected = false;
    private boolean fallbackStarted = false;
    private long lastPriceMessageTime = 0;

    private WebSocketSession session;

    @Autowired
    private PriceWebSocketHandler priceHandler;

    @PostConstruct
    public void init() {
        connect();
    }

    public synchronized void connect() {
        try {
            StandardWebSocketClient client = new StandardWebSocketClient();

            session = client.execute(new TextWebSocketHandler() {

                @Override
                public void afterConnectionEstablished(WebSocketSession session) {
                    isConnected = true;
                    logger.info("✅ WebSocket connected");

                    String subscribeMessage =
                            "{\"event\":\"subscribe\",\"channel\":\"charts\",\"symbol\":\"EURUSD\",\"timeframe\":\"M1\"}";

                    try {
                        session.sendMessage(new TextMessage(subscribeMessage));
                        logger.info("📤 Subscription message sent");
                    } catch (Exception e) {
                        logger.severe("❌ Failed to send subscription message: " + e.getMessage());
                    }
                }

                @Override
                protected void handleTextMessage(WebSocketSession session, TextMessage message) {
                    String payload = message.getPayload();

                    priceHandler.handleMessage(payload);

                    if (!payload.equalsIgnoreCase("heartbeat")) {
                        lastPriceMessageTime = System.currentTimeMillis();
                    }
                }

                @Override
                public void handleTransportError(WebSocketSession session, Throwable exception) {
                    isConnected = false;
                    logger.severe("❌ WebSocket error: " + exception.getMessage());
                    startFallbackSimulation();
                }

                @Override
                public void afterConnectionClosed(WebSocketSession session,
                                                  org.springframework.web.socket.CloseStatus status) {
                    isConnected = false;
                    logger.warning("⚠️ WebSocket closed: " + status);
                    startFallbackSimulation();
                }

            }, WS_URL).get();

        } catch (Exception e) {
            isConnected = false;
            logger.severe("❌ WebSocket connection failed: " + e.getMessage());
            startFallbackSimulation();
        }
    }

    @Scheduled(fixedDelay = 3000)
    public void monitorConnection() {
        if (!isConnected) {
            logger.warning("🔄 Reconnecting WebSocket...");
            connect();
            return;
        }

        boolean noPriceDataYet =
                lastPriceMessageTime == 0 &&
                !fallbackStarted;

        if (noPriceDataYet) {
            logger.warning("⚠️ WebSocket connected but only heartbeat received. Starting fallback demo prices.");
            startFallbackSimulation();
        }
    }

    public boolean isConnected() {
        return isConnected;
    }

    private synchronized void startFallbackSimulation() {
        if (fallbackStarted) {
            return;
        }

        fallbackStarted = true;

        new Thread(() -> {
            try {
                logger.info("✅ Fallback simulation mode started");

                while (true) {
                    double eur = 1.17650 + (Math.random() * 0.001);
                    double gbp = 1.36150 + (Math.random() * 0.001);
                    double usdJpy = 156.30 + (Math.random() * 0.30);
                    double xau = 4734.00 + (Math.random() * 5);
                    double btc = 65000 + (Math.random() * 500);

                    priceHandler.updateManualPrice("EURUSD", eur);
                    priceHandler.updateManualPrice("GBPUSD", gbp);
                    priceHandler.updateManualPrice("USDJPY", usdJpy);
                    priceHandler.updateManualPrice("XAUUSD", xau);
                    priceHandler.updateManualPrice("BTCUSD", btc);

                    Thread.sleep(1000);
                }

            } catch (Exception e) {
                logger.severe("Fallback simulation failed: " + e.getMessage());
            }
        }).start();
    }
}