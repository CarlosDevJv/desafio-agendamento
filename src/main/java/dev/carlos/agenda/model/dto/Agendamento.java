package dev.carlos.agenda.model.dto;

import java.time.OffsetDateTime;

public record Agendamento(String data, String hora, String nomeMedico) {
}
