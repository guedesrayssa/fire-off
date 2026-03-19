package com.suzano.backend.incident.service;

import com.suzano.backend.incident.dto.CreateIncidentRequestDTO;
import com.suzano.backend.incident.repository.IncidentRepository;
import org.springframework.stereotype.Service;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;

    public  IncidentService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    public String create(CreateIncidentRequestDTO body) {
        return incidentRepository.save(body);
    }
}
