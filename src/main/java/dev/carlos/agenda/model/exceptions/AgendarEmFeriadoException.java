package dev.carlos.agenda.model.exceptions;

public class AgendarEmFeriadoException extends RuntimeException {
    public AgendarEmFeriadoException() {
        super("Clinica fechada por conta do feriado");
    }
}
