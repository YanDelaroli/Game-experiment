package com.yandelaroli.rpgsolo.core.data;

public final class SaveStorageException extends RuntimeException {
    public SaveStorageException(String message) {
        super(message);
    }

    public SaveStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
