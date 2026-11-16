package com.epam.finaltask.config;


import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;
import org.locationtech.jts.io.WKTWriter;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class WktParser {

    private final GeometryFactory geometryFactory;

    public Geometry parseWkt(String wkt){
        WKTReader wktReader = new WKTReader(geometryFactory);
        Geometry geometry;
        try {
            geometry = wktReader.read(wkt);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        return geometry;
    }


    public String writeGeometry(Geometry geometry){
        WKTWriter wktWriter = new WKTWriter();
        return wktWriter.write(geometry);
    }

}
