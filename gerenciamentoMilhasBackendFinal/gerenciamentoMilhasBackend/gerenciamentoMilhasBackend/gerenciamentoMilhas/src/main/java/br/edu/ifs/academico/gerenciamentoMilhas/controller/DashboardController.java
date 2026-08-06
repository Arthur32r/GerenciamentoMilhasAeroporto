package br.edu.ifs.academico.gerenciamentoMilhas.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Aquisicao;
import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Cartao;
import br.edu.ifs.academico.gerenciamentoMilhas.Entity.StatusAquisicao;
import br.edu.ifs.academico.gerenciamentoMilhas.dto.DashboardResponse;
import br.edu.ifs.academico.gerenciamentoMilhas.service.AquisicaoService;
import br.edu.ifs.academico.gerenciamentoMilhas.service.CartaoService;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("api/dashboard")
public class DashboardController {
    @Autowired
    private CartaoService cartaoService;

    @Autowired
    private AquisicaoService aquisicaoService;

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(Principal principal) {
        // Descobre quem é o usuário logado
        String emailUsuario = principal.getName();

        DashboardResponse response = new DashboardResponse();

        // Busca todos os cartões desse usuário
        List<Cartao> cartoes = cartaoService.listarCartoesPorUsuario(emailUsuario);
        response.setTotalCartoes(cartoes.size());

        // Variáveis para as somas
        double aprovados = 0.0;
        double pendentes = 0.0;

        // Percorre cada cartão para somar as compras
        for (Cartao cartao : cartoes) {
            // Busca as compras daquele cartão
            List<Aquisicao> compras = aquisicaoService.listarComprasPorCartao(cartao.getId());

            for (Aquisicao compra : compras) {
                if (compra.getStatus() == StatusAquisicao.APROVADO) {
                    aprovados += compra.getPontosEstimados();
                } else if (compra.getStatus() == StatusAquisicao.PENDENTE) {
                    pendentes += compra.getPontosEstimados();
                }
            }
        }

        // Preenche os totais e retorna
        response.setTotalPontos(aprovados);
        response.setPontosPendentes(pendentes);
        response.setSaldoGeral(aprovados + pendentes);

        return ResponseEntity.ok(response);
    }
}
