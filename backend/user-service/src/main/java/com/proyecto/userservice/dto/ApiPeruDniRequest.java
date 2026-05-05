package com.proyecto.userservice.dto;

public class ApiPeruDniRequest {

    private final String dni;

    public ApiPeruDniRequest(String dni) {
        this.dni = dni;
    }

    public String getDni() {
        return dni;
    }
}
