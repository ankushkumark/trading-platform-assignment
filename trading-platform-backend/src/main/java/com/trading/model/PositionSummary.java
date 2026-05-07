package com.trading.model;

public class PositionSummary {

    private String symbol;
    private double netQuantity;
    private double averagePrice;
    private double marketPrice;
    private double unrealizedPnL;

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public double getNetQuantity() {
        return netQuantity;
    }

    public void setNetQuantity(double netQuantity) {
        this.netQuantity = netQuantity;
    }

    public double getAveragePrice() {
        return averagePrice;
    }

    public void setAveragePrice(double averagePrice) {
        this.averagePrice = averagePrice;
    }

    public double getMarketPrice() {
        return marketPrice;
    }

    public void setMarketPrice(double marketPrice) {
        this.marketPrice = marketPrice;
    }

    public double getUnrealizedPnL() {
        return unrealizedPnL;
    }

    public void setUnrealizedPnL(double unrealizedPnL) {
        this.unrealizedPnL = unrealizedPnL;
    }
}