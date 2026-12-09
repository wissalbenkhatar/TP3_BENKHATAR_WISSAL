package com.example.dao;

/** Exception métier : la quantité demandée dépasse le stock disponible. */
public class StockInsuffisantException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public StockInsuffisantException(String message) { super(message); }
}
