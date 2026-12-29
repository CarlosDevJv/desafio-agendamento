package dev.carlos.agenda.model.dto;

import jakarta.persistence.Embeddable;

import java.time.LocalDate;
@Embeddable
public record FeriasResponse(LocalDate from, LocalDate to) {
}
