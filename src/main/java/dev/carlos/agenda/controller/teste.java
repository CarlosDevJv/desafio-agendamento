package dev.carlos.agenda.controller;

import dev.carlos.agenda.model.entities.Profissional;
import dev.carlos.agenda.repositories.ProfissionalRepository;
import dev.carlos.agenda.service.AgendaService;
import dev.carlos.agenda.service.ProfissionalService;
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
    AgendaService agendaService;
    @Autowired
    ProfissionalService profissionalService;
    @Autowired
    ProfissionalRepository repository;

    @GetMapping("/disponibilidade")
    public ResponseEntity<?> horariosDisponiveis(){
        return ResponseEntity.ok().body(agendaService.horariosLivres("2026-12-30 10:30").toString());

    }

    @GetMapping ("/teste")
    public void teste(){
        Profissional profissional = repository.findByNome("Johan Libert");
        System.out.println(profissional.getFerias());
    }
}