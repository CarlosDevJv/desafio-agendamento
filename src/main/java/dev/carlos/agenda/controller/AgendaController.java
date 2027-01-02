package dev.carlos.agenda.controller;

import dev.carlos.agenda.model.dto.Agendamento;
import dev.carlos.agenda.model.dto.Disponibilidade;
import dev.carlos.agenda.repositories.ProfissionalRepository;
import dev.carlos.agenda.service.AgendaService;
import dev.carlos.agenda.service.ProfissionalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/agenda")
public class AgendaController {

    @Autowired
    AgendaService agendaService;
    @Autowired
    ProfissionalService profissionalService;
    @Autowired
    ProfissionalRepository repository;

    @GetMapping("/disponibilidade")
    public ResponseEntity<?> horariosDisponiveis(@RequestParam(required = false) Disponibilidade disponibilidade){
        return ResponseEntity.ok().body(agendaService.horariosLivres(disponibilidade.data()));
    }

    @PostMapping("/appointments")
    public ResponseEntity<?> agendar(@RequestBody Agendamento agendamento){
        agendaService.agendamento(agendamento);
        return ResponseEntity.status(HttpStatus.CREATED).body("Consulta Agendada");
    }

    @DeleteMapping("/appointments/{id}")
    public ResponseEntity<?> agendar(@PathVariable Long id){
        agendaService.cancelarAgendamento(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

}