package com.suzano.backend.incident.repository;

import com.suzano.backend.incident.dto.CreateIncidentRequestDTO;
import org.springframework.stereotype.Repository;

@Repository
public class IncidentRepository {
    public String save(CreateIncidentRequestDTO body){
        return "Success";
    }
}
