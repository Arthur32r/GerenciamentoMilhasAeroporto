package br.edu.ifs.academico.gerenciamentoMilhas.service;

import java.util.List;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Cartao;

public interface CartaoService {

    Cartao criarCartao(Cartao cartao, String usuarioEmail);

    List<Cartao> listarCartoesPorUsuario(String usuarioEmail);

}
