package br.edu.ifs.academico.gerenciamentoMilhas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.ProgramaPontos;

@Repository
public interface ProgramaPontosRepository extends JpaRepository<ProgramaPontos, Long>{

}
