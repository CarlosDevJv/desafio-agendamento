package dev.carlos.agenda.model.exceptions;

public class AgendamentoInexistente extends RuntimeException {
    public AgendamentoInexistente() {
        super("Consulta não existe");
    }
}
