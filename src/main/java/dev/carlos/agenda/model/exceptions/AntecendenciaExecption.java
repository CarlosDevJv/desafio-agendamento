package dev.carlos.agenda.model.exceptions;

public class AntecendenciaExecption extends RuntimeException {
    public AntecendenciaExecption() {
        super("Consultas devem ser marcadas pelo menos duas horas antes");
    }
}
