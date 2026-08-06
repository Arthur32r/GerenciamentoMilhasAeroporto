package br.edu.ifs.academico.gerenciamentoMilhas.Entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "aquisicao")
public class Aquisicao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double valor; // Valor da compra em Reais (R$)

    private LocalDate dataCompra; // Data da compra

    private String descricao; // Ex: "Abastecimento Posto Shell"

    private String comprovanteUrl; // Guardaremos o caminho/nome do arquivo aqui

    private Double pontosEstimados; // O sistema vai calcular e salvar aqui

    @Enumerated(EnumType.STRING)
    private StatusAquisicao status = StatusAquisicao.PENDENTE;

    // Toda compra pertence a um Cartão específico
    @ManyToOne
    @JoinColumn(name = "cartao_id", nullable = false)
    private Cartao cartao;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private Usuario usuario;
}
