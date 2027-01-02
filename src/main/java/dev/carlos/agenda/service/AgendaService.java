package dev.carlos.agenda.service;

import dev.carlos.agenda.model.dto.Agendamento;
import dev.carlos.agenda.model.dto.DataHoraAgendamento;
import dev.carlos.agenda.model.dto.Intervalo;
import dev.carlos.agenda.model.entities.Agenda;
import dev.carlos.agenda.model.entities.Profissional;
import dev.carlos.agenda.model.entities.enums.StatusConsulta;
import dev.carlos.agenda.model.exceptions.*;
import dev.carlos.agenda.repositories.AgendaRepository;
import dev.carlos.agenda.repositories.ProfissionalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AgendaService {

    @Autowired
    AgendaRepository agendaRepository;
    @Autowired
    ProfissionalRepository profissionalRepository;
    private final long DURACAO_CONSULTA = 30;
    private final int HORIZONTE = 60;
    private final int ANTECEDENCIA = 120;

    private final ZoneId FUSOSP = ZoneId.of("America/Sao_Paulo");

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    List<Intervalo> turno = List.of(new Intervalo(LocalTime.of(8, 0), LocalTime.of(12, 0))
            , new Intervalo(LocalTime.of(14, 0), LocalTime.of(18, 0)));

    private final Map<DayOfWeek, List<Intervalo>> horarios = Map.of(
            DayOfWeek.MONDAY, turno,
            DayOfWeek.TUESDAY, turno,
            DayOfWeek.WEDNESDAY, turno,
            DayOfWeek.THURSDAY, turno,
            DayOfWeek.FRIDAY, turno
    );


    public void agendamento(Agendamento agendamento){
        String dataHora = agendamento.data() + " " + agendamento.hora();
        OffsetDateTime dataAgendamento = converterDataHora(dataHora);

        ZonedDateTime dataHoraValidacao = dataAgendamento.atZoneSameInstant(FUSOSP);

        Profissional profissional = profissionalRepository.findByNome(agendamento.nomeMedico());
        if (profissional == null){throw new ProfissionalInexistenteException();}

        List<LocalTime> horariosLivres = horariosLivres(dataHoraValidacao.toLocalDate().toString());

        validarFerias(dataHoraValidacao.toLocalDate(), profissional);
        validarHorarioExpediente(dataHoraValidacao);
        validarHorizonte(dataHoraValidacao.toLocalDate());
        validarAntecedencia(dataAgendamento);
        validarDisponibilidade(dataHoraValidacao.toLocalTime(), horariosLivres);

        Agenda agenda = new Agenda(dataAgendamento, agendamento, profissional);
        validarFeriados(agenda, dataHoraValidacao);

        agendaRepository.save(agenda);
    }

    public void cancelarAgendamento(Long id){
        Agenda agenda = agendaRepository.findById(id).orElseThrow(AgendamentoInexistente::new);
        agenda.setStatusConsulta(StatusConsulta.CANCELADA);
        agendaRepository.save(agenda);
    }


    public List<LocalTime> horariosLivres(String dataInput){
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate dataAgendamento = LocalDate.parse(dataInput, dateTimeFormatter);

        List<Intervalo> dia = horarios.get(dataAgendamento.getDayOfWeek());


        verificaDiaDaSemana(horarios, dataAgendamento);

        List<LocalTime> horariosDisponiveis = new ArrayList<>();
        List<DataHoraAgendamento> horarioIndisponivel = indisponivel(dataAgendamento);

        for (Intervalo intervalo : dia){
            LocalTime slotAtual = intervalo.inicio();

            while (!slotAtual.plusMinutes(DURACAO_CONSULTA).isAfter(intervalo.fim())){

                LocalTime fimSlot = slotAtual.plusMinutes(DURACAO_CONSULTA);

                if (!temConflito(slotAtual, fimSlot, horarioIndisponivel)){
                    horariosDisponiveis.add(slotAtual);
                }
                slotAtual = fimSlot;
            }
        }


        return horariosDisponiveis;
    }


    public List<LocalTime> horariosLivres(LocalDate dataAgendamento){

        List<Intervalo> dia = horarios.get(dataAgendamento.getDayOfWeek());


        verificaDiaDaSemana(horarios, dataAgendamento);

        List<LocalTime> horariosDisponiveis = new ArrayList<>();
        List<DataHoraAgendamento> horarioIndisponivel = indisponivel(dataAgendamento);

        for (Intervalo intervalo : dia){
            LocalTime slotAtual = intervalo.inicio();

            while (!slotAtual.plusMinutes(DURACAO_CONSULTA).isAfter(intervalo.fim())){

                LocalTime fimSlot = slotAtual.plusMinutes(DURACAO_CONSULTA);

                if (!temConflito(slotAtual, fimSlot, horarioIndisponivel)){
                    horariosDisponiveis.add(slotAtual);
                }
                slotAtual = fimSlot;
            }
        }


        return horariosDisponiveis;
    }


    public List<DataHoraAgendamento> indisponivel(LocalDate dataAgendamento){


        OffsetDateTime inicio = dataAgendamento.atStartOfDay(FUSOSP)
                .toOffsetDateTime()
                .withOffsetSameInstant(ZoneOffset.UTC);

        OffsetDateTime fim = dataAgendamento.plusDays(1).atStartOfDay(FUSOSP)
                .toOffsetDateTime()
                .withOffsetSameInstant(ZoneOffset.UTC);

        return agendaRepository.horariosDoDia(inicio, fim)
                .stream()
                .map(agenda -> {
                    ZonedDateTime inicioSp = agenda.getDataHoraInicio().atZoneSameInstant(FUSOSP);
                    ZonedDateTime fimSp = agenda.getDataHoraFim().atZoneSameInstant(FUSOSP);
                return new DataHoraAgendamento(inicioSp.toLocalDate(), inicioSp.toLocalTime(), fimSp.toLocalTime());})
                .toList();
    }

    public boolean temConflito(LocalTime inicio, LocalTime fim, List<DataHoraAgendamento> horariosOcupados){
        for (DataHoraAgendamento agendamento : horariosOcupados){
            boolean conflito = inicio.isBefore(agendamento.fim()) && fim.isAfter(agendamento.inicio());
            if (conflito){
                return true;
            }
        }
        return false;
    }

    public OffsetDateTime converterDataHora(String input){
        LocalDateTime dataRecebida = LocalDateTime.parse(input, formatter);

        return dataRecebida
                .atZone(FUSOSP)
                .toOffsetDateTime()
                .withOffsetSameInstant(ZoneOffset.UTC);


    }
    private void validarAntecedencia(OffsetDateTime dataAgendamento){
        OffsetDateTime limiteMinimo = OffsetDateTime.now(FUSOSP).plusMinutes(ANTECEDENCIA);
        if (dataAgendamento.isBefore(limiteMinimo)) {
            throw new AntecedenciaExecption();
        }
    }

    private void validarFerias(LocalDate data, Profissional profissional) {
        if (profissional.getFerias() == null) return;

        boolean dentroDasFerias = !data.isBefore(profissional.getFerias().from()) && !data.isAfter(profissional.getFerias().to());
        if (dentroDasFerias) {
            throw new ProfissionalFeriasException();
        }
    }

    private void validarHorarioExpediente(ZonedDateTime dataHora) {
        var turnos = horarios.get(dataHora.getDayOfWeek());
        if (turnos == null || turnos.isEmpty()) {
            throw new AgendamentoForaDoHorarioException();
        }

        LocalTime hora = dataHora.toLocalTime();
        boolean dentroDeAlgumTurno = turnos.stream()
                .anyMatch(turno -> !hora.isBefore(turno.inicio()) && hora.isBefore(turno.fim()));

        if (!dentroDeAlgumTurno) {
            throw new AgendamentoForaDoHorarioException();
        }
    }

    private void validarDisponibilidade(LocalTime hora, List<LocalTime> horariosLivres) {
        if (!horariosLivres.contains(hora)) {
            throw new HorarioIndisponivelException();
        }
    }


    private void validarFeriados(Agenda agenda, ZonedDateTime dataHora){
        if (Agenda.FERIADOS.contains(dataHora.toLocalDate())){
            throw new ProfissionalFeriasException();
        }
    }

    private void verificaDiaDaSemana(Map<DayOfWeek, List<Intervalo>> horarios, LocalDate data){
        if (!horarios.containsKey(data.getDayOfWeek())){
            throw new FinalDeSemanaException();
        }
    }
    private void validarHorizonte(LocalDate diaAgendamento) {
        if (diaAgendamento.isAfter(LocalDate.now(FUSOSP).plusDays(HORIZONTE))) {
            throw new AgendamentoDistanteException();
        }
    }



}
