package com.trading.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.URI;
import java.util.logging.Logger;

@Service
public class WebSocketManager {

    private static final Logger logger =
            Logger.getLogger(WebSocketManager.class.getName());

    private static final String WS_BASE_URL =
            "ws://s138.sysfx.com:10106/ws?token=";

    private boolean isConnected = false;
    private WebSocketSession session;

    @Autowired
    private AuthService authService;

    @Autowired
    private PriceWebSocketHandler priceHandler;

    @PostConstruct
    public void init() {
        connect();
    }

    public synchronized void connect() {
        try {
            String token = authService.getToken();

            if (token == null || token.isBlank()) {

                logger.warning("⚠️ Token missing. Starting fallback simulation mode.");

                isConnected = true;

                startFallbackSimulation();

                return;
            }

            String wsUrl = WS_BASE_URL + token;

            StandardWebSocketClient client = new StandardWebSocketClient();

            session = client.execute(new TextWebSocketHandler() {

                @Override
                public void afterConnectionEstablished(WebSocketSession session) {
                    isConnected = true;
                    logger.info("✅ WebSocket connected");
                }

                @Override
                protected void handleTextMessage(WebSocketSession session, TextMessage message) {
                    priceHandler.handleMessage(message.getPayload());
                }

                @Override
                public void handleTransportError(WebSocketSession session, Throwable exception) {
                    isConnected = false;
                    logger.severe("❌ WebSocket error: " + exception.getMessage());
                }

                @Override
                public void afterConnectionClosed(WebSocketSession session,
                                                  org.springframework.web.socket.CloseStatus status) {
                    isConnected = false;
                    logger.warning("⚠️ WebSocket closed: " + status);
                }

            }, wsUrl).get();

        } catch (Exception e) {
            isConnected = false;
            logger.severe("❌ WebSocket connection failed: " + e.getMessage());
        }
    }

    @Scheduled(fixedDelay = 3000)
    public void reconnectIfNeeded() {
        if (!isConnected) {
            logger.warning("🔄 Reconnecting WebSocket...");
            connect();
        }
    }

    public boolean isConnected() {
        return isConnected;
    }
    private void startFallbackSimulation() {

        new Thread(() -> {

            try {

                while (true) {

                    double eur = 1.08 + (Math.random() * 0.01);
                    double gbp = 1.27 + (Math.random() * 0.01);
                    double btc = 1.50 + (Math.random() * 500);

                    priceHandler.updateManualPrice("EURUSD", eur);
                    priceHandler.updateManualPrice("GBPUSD", gbp);
                    priceHandler.updateManualPrice("BTCUSD", btc);

                    Thread.sleep(1000);

                }

            } catch (Exception e) {

                logger.severe("Fallback simulation failed");

            }

        }).start();
    }
}