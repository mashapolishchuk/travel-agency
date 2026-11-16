package com.epam.finaltask.config;

import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class JtsConfiguration {

    @Bean
    public GeometryFactory createGeometryFactory(){
        return new GeometryFactory(new PrecisionModel(), 4326);
    }
}
