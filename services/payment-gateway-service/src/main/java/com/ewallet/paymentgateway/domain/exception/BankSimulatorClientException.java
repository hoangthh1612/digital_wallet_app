package com.ewallet.paymentgateway.domain.exception;

/** Ném ra khi goi bank simulator that bai (network error, HTTP loi, response khong hop le...) */
public class BankSimulatorClientException extends RuntimeException {

    private final Integer httpStatus;
    private final String errorCode;

    public BankSimulatorClientException(String message) {
        this(message, null, null, null);
    }

    public BankSimulatorClientException(String message, Integer httpStatus, String errorCode, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
    }

    public Integer getHttpStatus() { return httpStatus; }
    public String getErrorCode() { return errorCode; }
}
