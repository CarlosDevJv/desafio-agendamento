package dev.carlos.agenda.model.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record Intervalo(LocalTime inicio, LocalTime fim) {

    public boolean dentroDoHorario(LocalTime inicioAgendamento, LocalTime fimAgendamento){
        return !inicioAgendamento.isBefore(inicio) && !fimAgendamento.isAfter(fim);
    }

}
