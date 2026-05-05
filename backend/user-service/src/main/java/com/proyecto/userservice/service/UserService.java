package com.proyecto.userservice.service;

import com.proyecto.userservice.dto.LoginRequest;
import com.proyecto.userservice.dto.RegisterRequest;
import com.proyecto.userservice.dto.UserResponse;
import com.proyecto.userservice.entity.User;
import com.proyecto.userservice.exception.AuthException;
import com.proyecto.userservice.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse registerUser(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new AuthException("La password y su confirmacion no coinciden");
        }

        String email = normalizeEmail(request.getEmail());
        String tipoDocumento = normalize(request.getTipoDocumento());
        String numeroDocumento = normalize(request.getNumeroDocumento());

        userRepository.findByEmail(email).ifPresent(user -> {
            throw new AuthException("El email ya se encuentra registrado", HttpStatus.CONFLICT);
        });

        userRepository.findByNumeroDocumento(numeroDocumento).ifPresent(user -> {
            throw new AuthException("El numero de documento ya se encuentra registrado", HttpStatus.CONFLICT);
        });

        User user = new User();
        user.setTipoDocumento(tipoDocumento);
        user.setNumeroDocumento(numeroDocumento);
        user.setNombres(normalize(request.getNombres()));
        user.setApellidoPaterno(normalize(request.getApellidoPaterno()));
        user.setApellidoMaterno(normalize(request.getApellidoMaterno()));
        user.setFechaNacimiento(request.getFechaNacimiento());
        user.setSexo(normalize(request.getSexo()));
        user.setEmail(email);
        user.setCelular(normalize(request.getCelular()));
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser;
        try {
            savedUser = userRepository.save(user);
        } catch (DataIntegrityViolationException exception) {
            throw new AuthException("El email o numero de documento ya se encuentra registrado", HttpStatus.CONFLICT);
        }
        return toResponse("Usuario registrado correctamente", savedUser);
    }

    @Transactional(readOnly = true)
    public UserResponse loginUser(LoginRequest request) {
        String tipoDocumento = normalize(request.getTipoDocumento());
        String numeroDocumento = normalize(request.getNumeroDocumento());

        User user = userRepository.findByTipoDocumentoAndNumeroDocumento(tipoDocumento, numeroDocumento)
                .orElseThrow(() -> new AuthException("Credenciales invalidas", HttpStatus.UNAUTHORIZED));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthException("Credenciales invalidas", HttpStatus.UNAUTHORIZED);
        }

        return toResponse("Inicio de sesion exitoso", user);
    }

    private UserResponse toResponse(String message, User user) {
        return new UserResponse(
                message,
                user.getId(),
                user.getTipoDocumento(),
                user.getNumeroDocumento(),
                user.getNombres(),
                user.getApellidoPaterno(),
                user.getApellidoMaterno(),
                user.getFechaNacimiento(),
                user.getSexo(),
                user.getEmail(),
                user.getCelular(),
                user.getCreatedAt()
        );
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }

    private String normalizeEmail(String email) {
        return normalize(email).toLowerCase();
    }
}
