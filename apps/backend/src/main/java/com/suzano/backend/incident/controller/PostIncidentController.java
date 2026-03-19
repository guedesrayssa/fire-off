package com.suzano.backend.incident.controller;

import com.suzano.backend.incident.dto.CreateIncidentRequestDTO;
import com.suzano.backend.incident.service.IncidentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/incident")
public class PostIncidentController {

    private final IncidentService incidentService;

    public PostIncidentController(IncidentService incidentService){
        this.incidentService = incidentService;
    }

    @PostMapping
    public ResponseEntity<String> postIncident(@RequestBody CreateIncidentRequestDTO body) {
        String response = incidentService.create(body);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
