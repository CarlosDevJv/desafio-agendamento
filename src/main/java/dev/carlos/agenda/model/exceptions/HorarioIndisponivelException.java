package dev.carlos.agenda.model.exceptions;

public class HorarioIndisponivelException extends RuntimeException {
    public HorarioIndisponivelException() {
        super("Esse horário já está ocupado");
    }
}
