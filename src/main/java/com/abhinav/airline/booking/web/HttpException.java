package com.abhinav.airline.booking.web;

public class HttpException extends RuntimeException {
    private final int status;

    public HttpException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() { return status; }

    public static HttpException badRequest(String msg)  { return new HttpException(400, msg); }
    public static HttpException notFound(String msg)    { return new HttpException(404, msg); }
    public static HttpException conflict(String msg)    { return new HttpException(409, msg); }
    public static HttpException unprocessable(String msg){ return new HttpException(422, msg); }
}
