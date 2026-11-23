package com.epam.finaltask.config;


import com.epam.finaltask.exception.InvalidRoutePathException;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;
import org.locationtech.jts.io.WKTWriter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class WktParser {
    private final ObjectProvider<WKTReader> wktReaderProvider;
    private final ObjectProvider<WKTWriter> wktWriterProvider;

    public Geometry parseWkt(String wkt){
        if (wkt == null || wkt.isBlank()) return null;
        Geometry geometry;
        try {
            geometry = wktReaderProvider.getObject().read(wkt);
        } catch (ParseException e) {
            throw new InvalidRoutePathException("Invalid route path format (WKT expected)", e);
        }
        return geometry;
    }

    public String writeGeometry(Geometry geometry){
        if (geometry == null) return null;
        return wktWriterProvider.getObject().write(geometry);
    }

}
