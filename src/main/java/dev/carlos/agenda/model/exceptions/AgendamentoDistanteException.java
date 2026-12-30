package dev.carlos.agenda.model.exceptions;

public class AgendamentoDistanteException extends RuntimeException {
    public AgendamentoDistanteException() {
        super("Consultas só podem ser marcadas dentro de um espaço de 60 dias");
    }
}
