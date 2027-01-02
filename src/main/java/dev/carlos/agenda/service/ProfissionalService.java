package dev.carlos.agenda.service;

import dev.carlos.agenda.model.dto.FeriasRequest;
import dev.carlos.agenda.model.dto.FeriasResponse;
import dev.carlos.agenda.model.entities.Profissional;
import dev.carlos.agenda.repositories.ProfissionalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class ProfissionalService {
    @Autowired
    ProfissionalRepository profissionalRepository;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public void escalaFerias(FeriasRequest ferias){

        Profissional profissional = profissionalRepository.findByNome(ferias.nome());

        LocalDate inicioFerias = converterData(ferias.from());
        LocalDate fimFerias = converterData(ferias.to());

        profissional.setFerias((new FeriasResponse(inicioFerias, fimFerias)));
        profissionalRepository.save(profissional);

    }



    public LocalDate converterData(String input){
        return LocalDate.parse(input, formatter);

    }
}
