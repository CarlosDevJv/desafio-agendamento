package dev.carlos.agenda.controller;

import dev.carlos.agenda.model.entities.Agenda;
import dev.carlos.agenda.service.AgendaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/agenda")
public class teste {

    @Autowired
    AgendaService service;

    @GetMapping("/disponibilidade")
    public ResponseEntity<?> horariosDisponiveis(){
        return ResponseEntity.ok().body(service.horariosLivres("2026-12-30 10:30").toString());

    }

    @PostMapping("/teste")
    public void teste(){
        service.agendamento("2026-12-30 10:30");
    }
}
