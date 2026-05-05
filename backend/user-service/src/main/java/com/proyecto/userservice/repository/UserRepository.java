package com.proyecto.userservice.repository;

import com.proyecto.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByNumeroDocumento(String numeroDocumento);

    Optional<User> findByTipoDocumentoAndNumeroDocumento(String tipoDocumento, String numeroDocumento);
}
