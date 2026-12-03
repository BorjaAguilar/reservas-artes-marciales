package com.borja.reservas.disciplina;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;

    public DisciplinaService(DisciplinaRepository disciplinaRepository){
        this.disciplinaRepository = disciplinaRepository;
    }

    public List<Disciplina> listarDisciplinas(){
        return disciplinaRepository.findAll(Sort.by("id"));
    }

    public Optional<Disciplina> buscarPorId(long id){
        return disciplinaRepository.findById(id);
    }

}
