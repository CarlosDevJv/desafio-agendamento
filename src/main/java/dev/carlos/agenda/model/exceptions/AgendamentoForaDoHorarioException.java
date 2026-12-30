package dev.carlos.agenda.model.exceptions;

public class AgendamentoForaDoHorarioException extends RuntimeException {
    public AgendamentoForaDoHorarioException() {
        super("A clínica está aberta entre 08:00-12:00 e 14:00-18:00");
    }
}
