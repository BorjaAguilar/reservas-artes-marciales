package com.borja.reservas.claseprogramada;


import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ClaseProgramadaService {

    private final ClaseProgramadaRepository claseProgramadaRepository;

    public ClaseProgramadaService(ClaseProgramadaRepository claseProgramadaRepository){
        this.claseProgramadaRepository = claseProgramadaRepository;
    }

    public List<ClaseProgramada> listarClases(){
        return claseProgramadaRepository.findAll(Sort.by("fecha", "horaInicio", "id"));
    }

    public List<ClaseProgramada> listarClasesEntre(LocalDate desde, LocalDate hasta){

        if(desde.isAfter(hasta)){
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }

        return claseProgramadaRepository.findByFechaBetween(
                desde,
                hasta,
                Sort.by("fecha", "horaInicio", "id")
        );
    }

}
