package dev.carlos.agenda.model.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record GrupoDisponibilidadeResponse(LocalDate data, List<LocalTime> horarios) {
}
