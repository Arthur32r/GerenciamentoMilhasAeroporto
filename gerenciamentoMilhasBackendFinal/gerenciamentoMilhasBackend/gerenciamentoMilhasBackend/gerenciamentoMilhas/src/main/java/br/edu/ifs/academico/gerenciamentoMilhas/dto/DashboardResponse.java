package br.edu.ifs.academico.gerenciamentoMilhas.dto;

import lombok.Data;

@Data
public class DashboardResponse {
    // Total de pontos já confirmados (Status = APROVADO)
    private Double totalPontos;

    // Pontos que ainda vão cair (Status = PENDENTE)
    private Double pontosPendentes;

    // Soma de tudo (Aprovado + Pendente)
    private Double saldoGeral;

    // Quantidade de cartões cadastrados
    private Integer totalCartoes;
}
