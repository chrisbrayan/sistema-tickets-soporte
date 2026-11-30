package com.utp.sistema_tickets.config;

import com.utp.sistema_tickets.model.Usuario;
import com.utp.sistema_tickets.model.Rol;
import com.utp.sistema_tickets.model.Categoria;
import com.utp.sistema_tickets.repository.UsuarioRepository;
import com.utp.sistema_tickets.repository.CategoriaRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
@Profile("prod")
public class ProductionDataInitializer {

    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    @Bean
    CommandLineRunner initializeProductionData(
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // Crear el primer administrador
            if (usuarioRepository
                    .findAllByRolOrderByIdAsc(Rol.ADMIN)
                    .isEmpty()) {

                if (adminEmail.isBlank() ||
                        adminPassword.length() < 12) {
                    throw new IllegalStateException(
                            "Configurar credenciales del administrador"
                    );
                }

                if (usuarioRepository
                        .findByEmailIgnoreCase(adminEmail)
                        .isPresent()) {
                    throw new IllegalStateException(
                            "El correo del administrador ya existe"
                    );
                }

                Usuario admin = new Usuario(
                        null,
                        "Administrador",
                        adminEmail,
                        passwordEncoder.encode(adminPassword),
                        Rol.ADMIN
                );

                usuarioRepository.save(admin);
            }

            // Crear categorias iniciales
            if (categoriaRepository.count() == 0) {

                categoriaRepository.saveAll(List.of(
                        new Categoria(null, "Hardware",
                                "Problemas de equipos"),
                        new Categoria(null, "Software",
                                "Problemas de aplicaciones"),
                        new Categoria(null, "Redes",
                                "Problemas de conectividad"),
                        new Categoria(null, "Accesos",
                                "Problemas de autenticacion"),
                        new Categoria(null, "Otros",
                                "Otras incidencias")
                ));
            }
        };
    }
}