package dev.carlos.agenda.model.exceptions;

public class ProfissionalInexistenteException extends RuntimeException {
    public ProfissionalInexistenteException() {
        super("Nome do profissional está incorreto");
    }
}
