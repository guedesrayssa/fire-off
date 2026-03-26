package com.suzano.backend.shared.geo;

import com.suzano.core.geo.GeoPoint;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;

/**
 * Utilitario para conversao entre GeoPoint (core) e JTS Point (PostGIS).
 * <p>
 * Centraliza a conversao para que o resto do backend possa trabalhar
 * com GeoPoint e apenas a camada de persistencia use JTS Point.
 */
public final class GeoPointConverter {

    /**
     * SRID 4326 = WGS84 (sistema de coordenadas GPS padrao).
     */
    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), 4326);

    private GeoPointConverter() {
        // Utility class
    }

    /**
     * Converte GeoPoint para JTS Point.
     * <p>
     * Atencao: JTS usa (X, Y) = (longitude, latitude).
     *
     * @param geoPoint ponto do dominio
     * @return Point do JTS para persistencia PostGIS
     */
    public static Point toPoint(GeoPoint geoPoint) {
        if (geoPoint == null) {
            return null;
        }
        return GEOMETRY_FACTORY.createPoint(
                new Coordinate(geoPoint.longitude(), geoPoint.latitude())
        );
    }

    /**
     * Converte JTS Point para GeoPoint.
     *
     * @param point Point do JTS/PostGIS
     * @return GeoPoint do dominio
     */
    public static GeoPoint toGeoPoint(Point point) {
        if (point == null) {
            return null;
        }
        // JTS Point: X = longitude, Y = latitude
        return new GeoPoint(point.getY(), point.getX());
    }

    /**
     * Cria um JTS Point a partir de latitude e longitude.
     *
     * @param latitude  latitude em graus decimais
     * @param longitude longitude em graus decimais
     * @return Point do JTS
     */
    public static Point createPoint(double latitude, double longitude) {
        return GEOMETRY_FACTORY.createPoint(new Coordinate(longitude, latitude));
    }
}
