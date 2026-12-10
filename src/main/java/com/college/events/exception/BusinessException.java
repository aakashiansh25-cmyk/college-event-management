package com.college.events.exception;

/** A rule was broken (event full, deadline passed, ...). The message is shown to the user. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
