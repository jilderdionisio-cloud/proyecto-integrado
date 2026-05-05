package com.proyecto.userservice.dto;

public class DniLookupResponse {

    private final String numeroDocumento;
    private final String nombres;
    private final String apellidoPaterno;
    private final String apellidoMaterno;

    public DniLookupResponse(
            String numeroDocumento,
            String nombres,
            String apellidoPaterno,
            String apellidoMaterno
    ) {
        this.numeroDocumento = numeroDocumento;
        this.nombres = nombres;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }
}
