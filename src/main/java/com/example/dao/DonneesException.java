package com.example.dao;

/** Erreur d'accès aux données (non vérifiée) : enveloppe les SQLException. */
public class DonneesException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DonneesException(String message) { super(message); }
    public DonneesException(String message, Throwable cause) { super(message, cause); }
}
