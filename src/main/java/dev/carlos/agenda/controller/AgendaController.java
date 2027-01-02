package dev.carlos.agenda.controller;

import dev.carlos.agenda.model.dto.Agendamento;
import dev.carlos.agenda.model.dto.Disponibilidade;
import dev.carlos.agenda.model.dto.DisponibilidadeConjunto;
import dev.carlos.agenda.model.dto.GrupoDisponibilidadeResponse;
import dev.carlos.agenda.repositories.ProfissionalRepository;
import dev.carlos.agenda.service.AgendaService;
import dev.carlos.agenda.service.ProfissionalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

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
    public ResponseEntity<?> horariosDisponiveis(DisponibilidadeConjunto disponibilidadeTeste){
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate dataAgendamentoInicio = LocalDate.parse(disponibilidadeTeste.from(), dateTimeFormatter);
        LocalDate dataAgendamentoFim = LocalDate.parse(disponibilidadeTeste.to(), dateTimeFormatter);



        List<GrupoDisponibilidadeResponse> disponibilidadeResponses = dataAgendamentoInicio
                .datesUntil(dataAgendamentoFim.plusDays(1))
                .map(data -> new GrupoDisponibilidadeResponse(data, agendaService.horariosLivres(data)))
                .toList();


        return ResponseEntity.ok().body(disponibilidadeResponses);
    }

    @GetMapping("/disponibilidade/dia")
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