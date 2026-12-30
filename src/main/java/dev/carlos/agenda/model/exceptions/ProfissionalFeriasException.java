package dev.carlos.agenda.model.exceptions;

public class ProfissionalFeriasException extends RuntimeException {
    public ProfissionalFeriasException() {
        super("O profissional estará de férias nessa data");
    }
}
