package org.example.practicaexamen.data.config;

import org.example.practicaexamen.data.CancionRepository;
import org.example.practicaexamen.data.GeneroRepository;
import org.example.practicaexamen.data.RolesRepository;
import org.example.practicaexamen.data.UserRepository;
import org.example.practicaexamen.data.model.CancionEntity;
import org.example.practicaexamen.data.model.GeneroEntity;
import org.example.practicaexamen.data.model.RolesEntity;
import org.example.practicaexamen.data.model.UserEntity;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

@Configuration
@Profile("dev")
public class DataLoader {

    @Bean
    ApplicationRunner cargarDatosIniciales(
            UserRepository userRepo,
            RolesRepository rolesRepo,
            GeneroRepository generoRepo,
            CancionRepository cancionRepo,
            PasswordEncoder encoder
    ) {
        return args -> {
            // 1. Roles
            RolesEntity adminRole = rolesRepo.findByRol("ROLE_ADMIN")
                    .orElseGet(() -> rolesRepo.save(RolesEntity.builder().rol("ROLE_ADMIN").build()));
            RolesEntity userRole = rolesRepo.findByRol("ROLE_USER")
                    .orElseGet(() -> rolesRepo.save(RolesEntity.builder().rol("ROLE_USER").build()));

            // 2. Usuarios
            UserEntity adminUser;
            UserEntity oscarUser;

            if (userRepo.count() == 0) {
                adminUser = userRepo.save(UserEntity.builder()
                        .name("admin")
                        .password(encoder.encode("admin123"))
                        .nombre("Administrador")
                        .email("admin@example.com")
                        .activado(true)
                        .roles(new HashSet<>(Set.of(adminRole, userRole)))
                        .build());

                oscarUser = userRepo.save(UserEntity.builder()
                        .name("oscar")
                        .password(encoder.encode("oscar"))
                        .nombre("Oscar")
                        .email("oscar@example.com")
                        .activado(true)
                        .roles(new HashSet<>(Set.of(userRole)))
                        .build());
            } else {
                adminUser = userRepo.findByName("admin").orElse(null);
                oscarUser = userRepo.findByName("oscar").orElse(null);
            }

            // 3. Géneros
            GeneroEntity rockClasico;
            GeneroEntity grunge;
            GeneroEntity alternativeRock;

            if (generoRepo.count() == 0) {
                rockClasico = generoRepo.save(GeneroEntity.builder().nombre("Classic Rock").build());
                grunge = generoRepo.save(GeneroEntity.builder().nombre("Grunge").build());
                alternativeRock = generoRepo.save(GeneroEntity.builder().nombre("Alternative Rock").build());
            } else {
                rockClasico = generoRepo.findAll().stream().findFirst().orElse(null);
                grunge = generoRepo.findAll().stream().skip(1).findFirst().orElse(rockClasico);
                alternativeRock = generoRepo.findAll().stream().skip(2).findFirst().orElse(rockClasico);
            }

            // 4. Canciones de prueba (Pearl Jam, Led Zeppelin y compañía)
            if (cancionRepo.count() == 0 && oscarUser != null && adminUser != null && rockClasico != null && grunge != null) {
                cancionRepo.save(CancionEntity.builder()
                        .titulo("Alive")
                        .banda("Pearl Jam")
                        .anio(1991)
                        .genero(grunge)
                        .propietario(oscarUser)
                        .build());

                cancionRepo.save(CancionEntity.builder()
                        .titulo("Black")
                        .banda("Pearl Jam")
                        .anio(1991)
                        .genero(grunge)
                        .propietario(oscarUser)
                        .build());

                cancionRepo.save(CancionEntity.builder()
                        .titulo("Stairway to Heaven")
                        .banda("Led Zeppelin")
                        .anio(1971)
                        .genero(rockClasico)
                        .propietario(adminUser)
                        .build());

                cancionRepo.save(CancionEntity.builder()
                        .titulo("Kashmir")
                        .banda("Led Zeppelin")
                        .anio(1975)
                        .genero(rockClasico)
                        .propietario(adminUser)
                        .build());

                cancionRepo.save(CancionEntity.builder()
                        .titulo("Black Hole Sun")
                        .banda("Soundgarden")
                        .anio(1994)
                        .genero(grunge)
                        .propietario(oscarUser)
                        .build());

                cancionRepo.save(CancionEntity.builder()
                        .titulo("Everlong")
                        .banda("Foo Fighters")
                        .anio(1997)
                        .genero(alternativeRock)
                        .propietario(adminUser)
                        .build());
            }
        };
    }
}