package com.mikels.citasaludservice.infrastructure.config;

import com.mikels.citasaludservice.adapter.out.persistence.FranjaHorariaRepositoryAdapter;
import com.mikels.citasaludservice.application.port.in.ConsultarDisponibilidadUseCase;
import com.mikels.citasaludservice.application.usecase.ConsultarDisponibilidadInteractor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public ConsultarDisponibilidadUseCase consultarDisponibilidadUseCase(
            FranjaHorariaRepositoryAdapter repository) {
        return new ConsultarDisponibilidadInteractor(repository);
    }
}
