package com.kwertie.controller.response;

/**
 * Generieke API-response wrapper
 *
 * @param <T> Type van de data
 */
public class ApiResponse<T> {

    private T data;
    private String status;

    public ApiResponse(T data, String status) {
        this.data = data;
        this.status = status;
    }

    public T getData() {
        return data;
    }

    public String getStatus() {
        return status;
    }
}
