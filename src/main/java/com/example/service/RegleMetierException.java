package com.example.service;
import jakarta.ejb.ApplicationException;
@ApplicationException(rollback=true)
public class RegleMetierException extends RuntimeException {
    private static final long serialVersionUID=1L;
    public RegleMetierException(String message){super(message);}
    public RegleMetierException(String message,Throwable cause){super(message,cause);}
}
