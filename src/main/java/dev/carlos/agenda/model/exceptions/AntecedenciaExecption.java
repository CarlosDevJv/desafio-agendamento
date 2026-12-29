package dev.carlos.agenda.model.exceptions;

public class AntecedenciaExecption extends RuntimeException {
    public AntecedenciaExecption() {
        super("Consultas devem ser marcadas pelo menos duas horas antes");
    }
}
