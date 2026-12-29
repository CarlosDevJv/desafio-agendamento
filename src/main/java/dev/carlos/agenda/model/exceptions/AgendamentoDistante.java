package dev.carlos.agenda.model.exceptions;

public class AgendamentoDistante extends RuntimeException {
    public AgendamentoDistante() {
        super("Consultas só podem ser marcadas dentro de um espaço de 60 dias");
    }
}
