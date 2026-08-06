package br.edu.ifs.academico.gerenciamentoMilhas.service;

import java.util.List;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Aquisicao;

public interface RelatorioService {

    /**
     * Gera o arquivo CSV com o extrato de pontos.
     * 
     * @param emailUsuario
     * @return Array de bytes do arquivo.
     */
    byte[] gerarRelatorioCsv(String emailUsuario);

    /**
     * Gera o arquivo PDF com o extrato de pontos formatado.
     * 
     * @param emailUsuario E-mail do usuário logado.
     * @return Array de bytes do arquivo.
     */
    byte[] gerarRelatorioPdf(String emailUsuario);

    List<Aquisicao> listarComprasAprovadas(String emailUsuario);
}