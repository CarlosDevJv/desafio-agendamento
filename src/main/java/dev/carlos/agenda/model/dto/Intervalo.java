package dev.carlos.agenda.model.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record Intervalo(LocalTime inicio, LocalTime fim) {
}
