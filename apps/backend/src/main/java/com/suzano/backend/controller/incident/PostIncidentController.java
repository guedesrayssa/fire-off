package com.suzano.backend.controller.incident;

import com.suzano.backend.service.IncidentService;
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
    public ResponseEntity<String> postIncident(@RequestBody String body) {
        String response = incidentService.create(body);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
