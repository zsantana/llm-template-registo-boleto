package com.boleto.bancario.exception;

public class BoletoJaRegistradoException extends RuntimeException {
    public BoletoJaRegistradoException(String message) {
        super(message);
    }
}
