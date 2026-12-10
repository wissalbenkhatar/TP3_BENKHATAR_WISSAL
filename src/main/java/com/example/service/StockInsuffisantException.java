package com.example.service;
public class StockInsuffisantException extends RegleMetierException {
    private static final long serialVersionUID=1L;
    public StockInsuffisantException(String message){super(message);}
}
