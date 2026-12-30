package dev.carlos.agenda.model.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDate;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(HorarioIndisponivelException.class)
    public ResponseEntity<String> horarioIndisponivel(HorarioIndisponivelException horarioIndisponivelException){
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(horarioIndisponivelException.getMessage());
    }

    @ExceptionHandler(AgendamentoDistanteException.class)
    public ResponseEntity<String> agendamentoDistante(AgendamentoDistanteException agendamentoDistante){
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(agendamentoDistante.getMessage()+ " " + LocalDate.now());
    }

    @ExceptionHandler(AgendarEmFeriadoException.class)
    public ResponseEntity<String> agendamentoFeriado(AgendarEmFeriadoException agendarEmFeriado){
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(agendarEmFeriado.getMessage());
    }

    @ExceptionHandler(AntecedenciaExecption.class)
    public ResponseEntity<String> antecedenciaMinima(AntecedenciaExecption antecedenciaExecption){
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(antecedenciaExecption.getMessage());
    }

    @ExceptionHandler(ProfissionalInexistenteException.class)
    public ResponseEntity<String> profissionalInexistente(ProfissionalInexistenteException profissionalInexistenteException){
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(profissionalInexistenteException.getMessage());
    }

    @ExceptionHandler(ProfissionalFeriasException.class)
    public ResponseEntity<String> profissionalIFerias(ProfissionalFeriasException profissionalFeriasException){
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(profissionalFeriasException.getMessage());
    }

    @ExceptionHandler(FinalDeSemanaException.class)
    public ResponseEntity<String> finalDeSemana(FinalDeSemanaException finalDeSemanaException){
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(finalDeSemanaException.getMessage());
    }

    @ExceptionHandler(AgendamentoForaDoHorarioException.class)
    public ResponseEntity<String> agendamentoForaDeHorario(AgendamentoForaDoHorarioException agendamentoForaDoHorarioException){
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(agendamentoForaDoHorarioException.getMessage());
    }

    @ExceptionHandler(AgendamentoInexistente.class)
    public ResponseEntity<String> agendamentoInexistente(AgendamentoInexistente agendamentoInexistente){
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(agendamentoInexistente.getMessage());
    }
}
