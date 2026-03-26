package com.suzano.backend.config.entity;

import com.suzano.core.enums.AlgorithmType;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;

import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "algorithm_configuration")
public class AlgorithmConfigurationEntity {

    @Id
    private Integer id = 1;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "algorithm_type", nullable = false, columnDefinition = "algorithm_type")
    private AlgorithmType algorithmType;

    @Column(name = "cluster_size", nullable = false)
    private Integer clusterSize;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "weights", nullable = false, columnDefinition = "jsonb")
    private Map<String, Double> weights;

    protected AlgorithmConfigurationEntity() {}

    public AlgorithmConfigurationEntity(AlgorithmType algorithmType, Integer clusterSize, Map<String, Double> weights) {
        this.id = 1;
        this.algorithmType = algorithmType;
        this.clusterSize = clusterSize;
        this.weights = weights;
    }

    public Integer getId() {
        return id;
    }

    public AlgorithmType getAlgorithmType() {
        return algorithmType;
    }

    public void setAlgorithmType(AlgorithmType algorithmType) {
        this.algorithmType = algorithmType;
    }

    public Integer getClusterSize() {
        return clusterSize;
    }

    public void setClusterSize(Integer clusterSize) {
        this.clusterSize = clusterSize;
    }

    public Map<String, Double> getWeights() {
        return weights != null ? weights : new HashMap<>();
    }

    public void setWeights(Map<String, Double> weights) {
        this.weights = weights;
    }
}
