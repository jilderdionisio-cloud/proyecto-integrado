package com.proyecto.userservice.service;

import com.proyecto.userservice.dto.ApiPeruDniRequest;
import com.proyecto.userservice.dto.ApiPeruDniResponse;
import com.proyecto.userservice.dto.DniLookupResponse;
import com.proyecto.userservice.exception.AuthException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class DniLookupService {

    private final RestClient restClient;
    private final String dniUrl;
    private final String token;

    public DniLookupService(
            RestClient restClient,
            @Value("${apiperu.dni-url}") String dniUrl,
            @Value("${apiperu.token}") String token
    ) {
        this.restClient = restClient;
        this.dniUrl = dniUrl;
        this.token = token;
    }

    public DniLookupResponse lookupDni(String dni) {
        String normalizedDni = normalizeDni(dni);

        if (token == null || token.isBlank()) {
            throw new AuthException("El token de ApiPeru no esta configurado", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        try {
            ApiPeruDniResponse apiResponse = restClient.post()
                    .uri(dniUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + token)
                    .body(new ApiPeruDniRequest(normalizedDni))
                    .retrieve()
                    .body(ApiPeruDniResponse.class);

            if (apiResponse == null || !apiResponse.isSuccess() || apiResponse.getData() == null) {
                String message = apiResponse != null && apiResponse.getMessage() != null
                        ? apiResponse.getMessage()
                        : "No se encontraron datos para el DNI indicado";
                throw new AuthException(message, HttpStatus.NOT_FOUND);
            }

            ApiPeruDniResponse.Data data = apiResponse.getData();
            return new DniLookupResponse(
                    data.getNumero(),
                    data.getNombres(),
                    data.getApellidoPaterno(),
                    data.getApellidoMaterno()
            );
        } catch (RestClientException exception) {
            throw new AuthException("No se pudo consultar el DNI en ApiPeru", HttpStatus.BAD_GATEWAY);
        }
    }

    private String normalizeDni(String dni) {
        if (dni == null || !dni.matches("\\d{8}")) {
            throw new AuthException("El DNI debe tener exactamente 8 digitos");
        }
        return dni;
    }
}
