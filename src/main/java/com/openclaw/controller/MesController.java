package com.openclaw.controller;

import com.openclaw.service.MesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/mes")
public class MesController {

    @Autowired
    private MesService mesService;

    @GetMapping("/cpeixunfugailv")
    public ResponseEntity<Map<String, Object>> getCpeixunFugailv() {
        return ResponseEntity.ok(mesService.getCpeixunFugailv());
    }
}
