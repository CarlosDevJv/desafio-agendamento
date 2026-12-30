package dev.carlos.agenda.model.exceptions;

public class FinalDeSemanaException extends RuntimeException {
    public FinalDeSemanaException() {
        super("Clinica fechada durante finais de semana");
    }
}
