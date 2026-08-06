package br.edu.ifs.academico.gerenciamentoMilhas.service.serviceImpl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.ProgramaPontos;
import br.edu.ifs.academico.gerenciamentoMilhas.repository.ProgramaPontosRepository;
import br.edu.ifs.academico.gerenciamentoMilhas.service.ProgramaPontosService;

@Service
public class ProgramaPontosServiceImpl implements ProgramaPontosService {

    @Autowired
    private ProgramaPontosRepository programaPontosRepository;
    
    @Override
    public List<ProgramaPontos> listarTodos() {
        return programaPontosRepository.findAll();
    }

    @Override
    public ProgramaPontos salvar(ProgramaPontos programa) {
        return programaPontosRepository.save(programa);
    }
    
    @Override
    public Optional<ProgramaPontos> buscarPorId(long id) {
        return programaPontosRepository.findById(id);
    }
}