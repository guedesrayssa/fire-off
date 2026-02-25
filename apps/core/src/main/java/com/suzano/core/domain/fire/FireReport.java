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
    private double confidence;
    private String rawData;
    private String reporterName;
    private String reporterContact;
    private boolean verified;
    private Incident incident;
    private String notes;

    /**
     * Cria um FireReport com o ‘ID’ especificado.
     *
     * @param id identificador único do reporte
     * @param source fonte do reporte
     * @param reportedLocation localização reportada
     */
    public FireReport(String id, ReportSource source, GeoPoint reportedLocation) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.source = Objects.requireNonNull(source, "Fonte não pode ser nula");
        this.reportedLocation = Objects.requireNonNull(reportedLocation, "Localização não pode ser nula");
        this.reportedAt = Instant.now();
        this.confidence = source.getBaseConfidence();
        this.verified = false;
    }

    /**
     * Cria um FireReport com UUID gerado automaticamente.
     *
     * @param source fonte do reporte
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
     * Retorna o nível de confiança do reporte.
     *
     * @return confiança entre 0.0 e 1.0
     */
    public double getConfidence() {
        return confidence;
    }

    /**
     * Define o nível de confiança do reporte.
     *
     * @param confidence valor entre 0.0 e 1.0
     * @throws IllegalArgumentException se o valor estiver fora do intervalo
     */
    public void setConfidence(double confidence) {
        if (confidence < 0 || confidence > 1) {
            throw new IllegalArgumentException("Confiança deve estar entre 0 e 1");
        }
        this.confidence = confidence;
    }

    /**
     * Retorna os dados brutos do reporte (ex: payload de satélite).
     *
     * @return dados brutos ou null
     */
    public String getRawData() {
        return rawData;
    }

    /**
     * Define os dados brutos do reporte.
     *
     * @param rawData dados brutos
     */
    public void setRawData(String rawData) {
        this.rawData = rawData;
    }

    /**
     * Retorna o nome do reportador (para fontes humanas).
     *
     * @return nome ou null
     */
    public String getReporterName() {
        return reporterName;
    }

    /**
     * Define o nome do reportador.
     *
     * @param reporterName nome
     */
    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    /**
     * Retorna o contato do reportador.
     *
     * @return contato (telefone/email) ou null
     */
    public String getReporterContact() {
        return reporterContact;
    }

    /**
     * Define o contato do reportador.
     *
     * @param reporterContact contato
     */
    public void setReporterContact(String reporterContact) {
        this.reporterContact = reporterContact;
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
     * Verifica se o reporte tem alta confiança (>= 0.8).
     *
     * @return true se alta confiança
     */
    public boolean isHighConfidence() {
        return confidence >= 0.8;
    }

    /**
     * Verifica se o reporte precisa de verificação adicional.
     *
     * @return true se confiança < 0.8
     */
    public boolean requiresVerification() {
        return confidence < 0.8;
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

    @Override
    public String toString() {
        return String.format("FireReport[%s, %s, confiança=%.2f, verificado=%s]",
                id.substring(0, Math.min(8, id.length())), source, confidence, verified);
    }
}
