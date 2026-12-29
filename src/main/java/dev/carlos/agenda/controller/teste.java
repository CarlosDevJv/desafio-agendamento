package dev.carlos.agenda.controller;

import dev.carlos.agenda.model.dto.FeriasRequest;
import dev.carlos.agenda.service.AgendaService;
import dev.carlos.agenda.service.ProfissionalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/agenda")
public class teste {

    @Autowired
    AgendaService agendaService;
    @Autowired
    ProfissionalService profissionalService;

    @GetMapping("/disponibilidade")
    public ResponseEntity<?> horariosDisponiveis(){
        return ResponseEntity.ok().body(agendaService.horariosLivres("2026-12-30 10:30").toString());

    }

    @PostMapping("/teste")
    public void teste(@RequestBody FeriasRequest request){
        profissionalService.escalaFerias(request);
    }
}
