package dev.carlos.agenda.model.exceptions;

public class AgendarEmFeriado extends RuntimeException {
    public AgendarEmFeriado() {
        super("Clinica fechada por conta do feriado");
    }
}
