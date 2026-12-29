package dev.carlos.agenda.model.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record DataHoraAgendamento(LocalDate data, LocalTime inicio, LocalTime fim) {
}
