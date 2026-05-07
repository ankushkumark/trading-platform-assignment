package com.trading.controller;

import com.trading.model.PriceTick;
import com.trading.model.Trade;
import com.trading.repository.TradeRepository;
import com.trading.service.PriceWebSocketHandler;
import com.trading.service.WebSocketManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.trading.model.PositionSummary;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class TradingController {

    @Autowired
    private PriceWebSocketHandler priceHandler;

    @Autowired
    private TradeRepository tradeRepository;

    @Autowired
    private WebSocketManager webSocketManager;

    @GetMapping("/prices")
    public Map<String, PriceTick> getLivePrices() {
        return priceHandler.getLatestPrices();
    }

    @PostMapping("/orders")
    public Trade placeOrder(@RequestBody Trade order) {

        if (order.getSymbol() == null || order.getSymbol().isBlank()) {
            throw new RuntimeException("Symbol is required");
        }

        if (order.getSide() == null ||
                (!order.getSide().equalsIgnoreCase("Buy") &&
                 !order.getSide().equalsIgnoreCase("Sell"))) {
            throw new RuntimeException("Side must be Buy or Sell");
        }

        if (order.getQuantity() == null || order.getQuantity() <= 0) {
            throw new RuntimeException("Quantity must be positive");
        }

        Double currentPrice = priceHandler.getPrice(order.getSymbol());

        if (currentPrice == null || currentPrice <= 0) {
            throw new RuntimeException("No live price available for symbol: " + order.getSymbol());
        }

        order.setPrice(currentPrice);
        order.setTimestamp(LocalDateTime.now());
        order.setStatus("Filled");

        return tradeRepository.save(order);
    }

    @GetMapping("/trades")
    public List<Trade> getTradeHistory() {
        return tradeRepository.findAll();
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("backend", "UP");
        status.put("webSocketConnected", webSocketManager.isConnected());
        status.put("priceSymbols", priceHandler.getLatestPrices().keySet());
        return status;
    }
    
    @GetMapping("/positions")
    public List<PositionSummary> getPositions() {

        List<Trade> trades = tradeRepository.findAll();

        Map<String, PositionSummary> positions = new LinkedHashMap<>();

        for (Trade trade : trades) {

            String symbol = trade.getSymbol();

            PositionSummary position =
                    positions.getOrDefault(symbol, new PositionSummary());

            position.setSymbol(symbol);

            double qty = trade.getQuantity();

            // Buy = positive, Sell = negative
            if (trade.getSide().equalsIgnoreCase("Sell")) {
                qty = -qty;
            }

            double currentNetQty =
                    position.getNetQuantity() + qty;

            position.setNetQuantity(currentNetQty);

            // Simple avg price logic
            double totalCost =
                    (position.getAveragePrice() *
                            Math.abs(position.getNetQuantity()))
                            +
                            (trade.getPrice() *
                                    Math.abs(qty));

            double totalQty =
                    Math.abs(position.getNetQuantity())
                            +
                            Math.abs(qty);

            if (totalQty > 0) {
                position.setAveragePrice(totalCost / totalQty);
            }

            Double marketPrice =
                    priceHandler.getPrice(symbol);

            position.setMarketPrice(marketPrice);

            double pnl =
                    (marketPrice -
                            position.getAveragePrice())
                            *
                            currentNetQty;

            position.setUnrealizedPnL(pnl);

            positions.put(symbol, position);
        }

        return positions.values().stream().toList();
    }
}