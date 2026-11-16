package com.epam.finaltask.config;

import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.locationtech.jts.io.WKTReader;
import org.locationtech.jts.io.WKTWriter;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;


@Configuration
public class JtsConfiguration {

    @Bean
    public GeometryFactory createGeometryFactory(){
        return new GeometryFactory(new PrecisionModel(), 4326);
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public WKTReader createWktReader(GeometryFactory geometryFactory){
        return new WKTReader(geometryFactory);
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public WKTWriter createWktWriter(){
        return new WKTWriter();
    }

}
