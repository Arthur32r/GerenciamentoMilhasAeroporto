package br.edu.ifs.academico.gerenciamentoMilhas.service;

import java.util.List;
import java.util.Optional;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.ProgramaPontos;

public interface ProgramaPontosService {
    List<ProgramaPontos> listarTodos();
    ProgramaPontos salvar(ProgramaPontos programa);
    Optional<ProgramaPontos> buscarPorId(long id);
}