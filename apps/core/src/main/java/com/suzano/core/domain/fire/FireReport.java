package com.suzano.core.domain.fire;

import com.suzano.core.enums.ReportSource;
import com.suzano.core.geo.GeoPoint;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Reporte de Incêndio.
 * Representa uma notificação inicial de um potencial foco de incêndio, antes da confirmação.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public class FireReport {

    private final String id;
    private ReportSource source;
    private GeoPoint reportedLocation;
    private Instant reportedAt;
    private boolean verified;
    private Incident incident;
    private String notes;

    /**
     * Cria um FireReport com o ‘ID’ especificado.
     *
     * @param id               identificador único do reporte
     * @param source           fonte do reporte
     * @param reportedLocation localização reportada
     */
    public FireReport(String id, ReportSource source, GeoPoint reportedLocation) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.source = Objects.requireNonNull(source, "Fonte não pode ser nula");
        this.reportedLocation = Objects.requireNonNull(reportedLocation, "Localização não pode ser nula");
        this.reportedAt = Instant.now();
        this.verified = false;
    }

    /**
     * Cria um FireReport com UUID gerado automaticamente.
     *
     * @param source           fonte do reporte
     * @param reportedLocation localização reportada
     */
    public FireReport(ReportSource source, GeoPoint reportedLocation) {
        this(UUID.randomUUID().toString(), source, reportedLocation);
    }

    // Getters e Setters

    /**
     * Retorna o identificador único do reporte.
     *
     * @return ID do reporte
     */
    public String getId() {
        return id;
    }

    /**
     * Retorna a fonte do reporte.
     *
     * @return tipo de fonte
     */
    public ReportSource getSource() {
        return source;
    }

    /**
     * Define a fonte do reporte.
     *
     * @param source tipo de fonte
     */
    public void setSource(ReportSource source) {
        this.source = Objects.requireNonNull(source, "Fonte não pode ser nula");
    }

    /**
     * Retorna a localização reportada do potencial incêndio.
     *
     * @return ponto geográfico
     */
    public GeoPoint getReportedLocation() {
        return reportedLocation;
    }

    /**
     * Define a localização reportada.
     *
     * @param reportedLocation ponto geográfico
     */
    public void setReportedLocation(GeoPoint reportedLocation) {
        this.reportedLocation = Objects.requireNonNull(reportedLocation, "Localização não pode ser nula");
    }

    /**
     * Retorna o momento em que o reporte foi recebido.
     *
     * @return timestamp do reporte
     */
    public Instant getReportedAt() {
        return reportedAt;
    }

    /**
     * Define o momento do reporte.
     *
     * @param reportedAt timestamp
     */
    public void setReportedAt(Instant reportedAt) {
        this.reportedAt = reportedAt;
    }

    /**
     * Verifica se o reporte foi verificado em campo.
     *
     * @return true se verificado
     */
    public boolean isVerified() {
        return verified;
    }

    /**
     * Define o status de verificação do reporte.
     *
     * @param verified true se verificado
     */
    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    /**
     * Retorna o incidente associado a este reporte.
     *
     * @return incidente ou null se não associado
     */
    public Incident getIncident() {
        return incident;
    }

    /**
     * Define o incidente associado. Método interno usado por Incident.
     *
     * @param incident incidente
     */
    void setIncident(Incident incident) {
        this.incident = incident;
    }

    /**
     * Retorna as notas/observações sobre o reporte.
     *
     * @return notas ou null
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Define as notas/observações.
     *
     * @param notes notas
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    // Métodos de operação

    /**
     * Marca este reporte como verificado em campo.
     */
    public void verify() {
        this.verified = true;
    }

    /**
     * Verifica se o reporte é de uma fonte automatizada (satélite, sensor).
     *
     * @return true se automatizado
     */
    public boolean isAutomatedSource() {
        return source.isAutomated();
    }

    /**
     * Verifica se o reporte é de uma fonte humana (torre, patrulha, cidadão).
     *
     * @return true se humano
     */
    public boolean isHumanSource() {
        return source.isHuman();
    }

    /**
     * Calcula a distância até outro reporte.
     *
     * @param other outro reporte
     * @return distância em km
     */
    public double distanceTo(FireReport other) {
        return reportedLocation.distanceTo(other.reportedLocation);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FireReport that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}
