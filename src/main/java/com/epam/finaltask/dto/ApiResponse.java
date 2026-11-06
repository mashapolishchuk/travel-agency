package com.epam.finaltask.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Setter
@Getter
@AllArgsConstructor
public class ApiResponse<T> {
    private HttpStatusCode statusCode;
    private String statusMessage;
    private T data;
}
