package com.suzano.backend.service;

import com.suzano.backend.repository.IncidentRepository;
import org.springframework.stereotype.Service;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;

    public  IncidentService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    public String create(String body) {
        return incidentRepository.save(body);
    }
}
