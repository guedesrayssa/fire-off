package com.suzano.core.geo;

/**
 * Funções utilitárias geográficas para cálculos de distância.
 * Fornece tanto aproximações rápidas quanto cálculos precisos.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public final class GeoUtils {

    /**
     * Raio médio da Terra em quilômetros
     */
    public static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * Quilômetros aproximados por grau de latitude no equador
     */
    public static final double DEG_TO_KM = 111.32;

    private GeoUtils() {
        // Classe utilitária, previne instanciação
    }

    /**
     * Cálculo rápido de distância usando aproximação equirretangular.
     * Preciso para distâncias até ~500km em latitudes médias.
     * Muito mais rápido que Haversine para cálculos em massa.
     *
     * @param p1 primeiro ponto
     * @param p2 segundo ponto
     * @return distância em quilômetros
     */
    public static double fastDistance(GeoPoint p1, GeoPoint p2) {
        return fastDistance(p1.latitude(), p1.longitude(), p2.latitude(), p2.longitude());
    }

    /**
     * Cálculo rápido de distância usando aproximação equirretangular.
     *
     * @param lat1 latitude do primeiro ponto
     * @param lon1 longitude do primeiro ponto
     * @param lat2 latitude do segundo ponto
     * @param lon2 longitude do segundo ponto
     * @return distância em quilômetros
     */
    public static double fastDistance(double lat1, double lon1, double lat2, double lon2) {
        double avgLat = Math.toRadians((lat1 + lat2) / 2);
        double dx = (lon2 - lon1) * Math.cos(avgLat);
        double dy = lat2 - lat1;
        return DEG_TO_KM * Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Cálculo preciso de distância usando a fórmula de Haversine.
     * Considera a curvatura da Terra e é preciso globalmente.
     *
     * @param p1 primeiro ponto
     * @param p2 segundo ponto
     * @return distância em quilômetros
     */
    public static double haversine(GeoPoint p1, GeoPoint p2) {
        return haversine(p1.latitude(), p1.longitude(), p2.latitude(), p2.longitude());
    }

    /**
     * Cálculo preciso de distância usando a fórmula de Haversine.
     *
     * @param lat1 latitude do primeiro ponto (graus)
     * @param lon1 longitude do primeiro ponto (graus)
     * @param lat2 latitude do segundo ponto (graus)
     * @param lon2 longitude do segundo ponto (graus)
     * @return distância em quilômetros
     */
    public static double haversine(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(radLat1) * Math.cos(radLat2)
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    /**
     * Calcula o azimute (bearing) do ponto 1 ao ponto 2.
     *
     * @param p1 ponto de partida
     * @param p2 ponto de destino
     * @return azimute em graus (0-360, onde 0 é norte)
     */
    public static double bearing(GeoPoint p1, GeoPoint p2) {
        double lat1 = Math.toRadians(p1.latitude());
        double lat2 = Math.toRadians(p2.latitude());
        double dLon = Math.toRadians(p2.longitude() - p1.longitude());

        double x = Math.sin(dLon) * Math.cos(lat2);
        double y = Math.cos(lat1) * Math.sin(lat2) - Math.sin(lat1) * Math.cos(lat2) * Math.cos(dLon);

        double bearing = Math.toDegrees(Math.atan2(x, y));
        return (bearing + 360) % 360;
    }

    /**
     * Calcula um ponto de destino dado ponto de partida, azimute e distância.
     *
     * @param start          ponto de partida
     * @param bearingDegrees azimute em graus
     * @param distanceKm     distância em quilômetros
     * @return ponto de destino
     */
    public static GeoPoint destination(GeoPoint start, double bearingDegrees, double distanceKm) {
        double lat1 = Math.toRadians(start.latitude());
        double lon1 = Math.toRadians(start.longitude());
        double bearing = Math.toRadians(bearingDegrees);
        double angularDistance = distanceKm / EARTH_RADIUS_KM;

        double lat2 = Math.asin(
                Math.sin(lat1) * Math.cos(angularDistance)
                        + Math.cos(lat1) * Math.sin(angularDistance) * Math.cos(bearing)
        );

        double lon2 = lon1 + Math.atan2(
                Math.sin(bearing) * Math.sin(angularDistance) * Math.cos(lat1),
                Math.cos(angularDistance) - Math.sin(lat1) * Math.sin(lat2)
        );

        return new GeoPoint(Math.toDegrees(lat2), Math.toDegrees(lon2), start.altitude());
    }

    /**
     * Calcula o ponto médio entre dois pontos.
     *
     * @param p1 primeiro ponto
     * @param p2 segundo ponto
     * @return ponto médio
     */
    public static GeoPoint midpoint(GeoPoint p1, GeoPoint p2) {
        double lat1 = Math.toRadians(p1.latitude());
        double lon1 = Math.toRadians(p1.longitude());
        double lat2 = Math.toRadians(p2.latitude());
        double dLon = Math.toRadians(p2.longitude() - p1.longitude());

        double bx = Math.cos(lat2) * Math.cos(dLon);
        double by = Math.cos(lat2) * Math.sin(dLon);

        double lat3 = Math.atan2(
                Math.sin(lat1) + Math.sin(lat2),
                Math.sqrt((Math.cos(lat1) + bx) * (Math.cos(lat1) + bx) + by * by)
        );
        double lon3 = lon1 + Math.atan2(by, Math.cos(lat1) + bx);

        double avgAltitude = (p1.altitude() + p2.altitude()) / 2;

        return new GeoPoint(Math.toDegrees(lat3), Math.toDegrees(lon3), avgAltitude);
    }

    /**
     * Verifica se um ponto está dentro de uma caixa delimitadora.
     *
     * @param point  o ponto a verificar
     * @param minLat latitude mínima
     * @param maxLat latitude máxima
     * @param minLon longitude mínima
     * @param maxLon longitude máxima
     * @return true se o ponto estiver dentro da caixa delimitadora
     */
    public static boolean isInBoundingBox(GeoPoint point,
                                          double minLat, double maxLat,
                                          double minLon, double maxLon) {
        return point.latitude() >= minLat && point.latitude() <= maxLat
                && point.longitude() >= minLon && point.longitude() <= maxLon;
    }

    /**
     * Calcula a caixa delimitadora que contém todos os pontos dados com margem.
     *
     * @param points    array de pontos
     * @param paddingKm margem em quilômetros a adicionar em cada borda
     * @return array de [minLat, maxLat, minLon, maxLon]
     */
    public static double[] boundingBox(GeoPoint[] points, double paddingKm) {
        if (points == null || points.length == 0) {
            throw new IllegalArgumentException("Array de pontos não pode ser nulo ou vazio");
        }

        double minLat = Double.MAX_VALUE;
        double maxLat = -Double.MAX_VALUE;
        double minLon = Double.MAX_VALUE;
        double maxLon = -Double.MAX_VALUE;

        for (GeoPoint p : points) {
            minLat = Math.min(minLat, p.latitude());
            maxLat = Math.max(maxLat, p.latitude());
            minLon = Math.min(minLon, p.longitude());
            maxLon = Math.max(maxLon, p.longitude());
        }

        double latPadding = paddingKm / DEG_TO_KM;
        double avgLat = (minLat + maxLat) / 2;
        double lonPadding = paddingKm / (DEG_TO_KM * Math.cos(Math.toRadians(avgLat)));

        return new double[]{
                minLat - latPadding,
                maxLat + latPadding,
                minLon - lonPadding,
                maxLon + lonPadding
        };
    }
}
