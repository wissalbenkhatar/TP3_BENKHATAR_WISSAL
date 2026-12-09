package com.example.dao;

/** Violation d'une contrainte d'intégrité (ex. clé étrangère). */
public class ContrainteException extends DonneesException {
    private static final long serialVersionUID = 1L;

    public ContrainteException(String message, Throwable cause) { super(message, cause); }
}
