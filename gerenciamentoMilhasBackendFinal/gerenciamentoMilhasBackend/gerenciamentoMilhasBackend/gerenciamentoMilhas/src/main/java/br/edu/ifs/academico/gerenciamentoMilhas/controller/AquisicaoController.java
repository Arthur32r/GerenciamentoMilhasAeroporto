package br.edu.ifs.academico.gerenciamentoMilhas.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Aquisicao;
import br.edu.ifs.academico.gerenciamentoMilhas.Entity.StatusAquisicao;
import br.edu.ifs.academico.gerenciamentoMilhas.service.AquisicaoService;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/aquisicoes")
public class AquisicaoController {

    @Autowired
    private AquisicaoService aquisicaoService;

    @PostMapping
    public ResponseEntity<Aquisicao> registrar(
            @RequestParam("valor") Double valor,
            @RequestParam("descricao") String descricao,
            @RequestParam("cartaoId") Long cartaoId,
            @RequestParam("dataCompra") String dataCompra,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        try {
            // Cria o objeto Aquisicao com os dados recebidos
            Aquisicao aquisicao = new Aquisicao();
            aquisicao.setValor(valor);
            aquisicao.setDescricao(descricao);

            // Converte a string YYYY-MM-DD para LocalDate
            aquisicao.setDataCompra(java.time.LocalDate.parse(dataCompra));

            // Chama o serviço passando o arquivo
            Aquisicao salva = aquisicaoService.registrarCompra(aquisicao, cartaoId, file);

            return ResponseEntity.status(201).body(salva);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Endpoint para mudar o status (Aprovar ou Rejeitar).
     * URL: PATCH /api/aquisicoes/{id}/status?status=APROVADO
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<Aquisicao> atualizarStatus(
            @PathVariable Long id,
            @RequestParam("status") StatusAquisicao status) {
        Aquisicao atualizada = aquisicaoService.atualizarStatus(id, status);
        return ResponseEntity.ok(atualizada);
    }

    @GetMapping("/cartao/{cartaoId}")
    public ResponseEntity<List<Aquisicao>> listarPorCartao(@PathVariable Long cartaoId) {
        return ResponseEntity.ok(aquisicaoService.listarComprasPorCartao(cartaoId));
    }

    // arquivo AquisicaoController.java
    @GetMapping("/pendentes")
    public ResponseEntity<List<Aquisicao>> listarPendentes() {
        return ResponseEntity.ok(aquisicaoService.listarPendentes());
    }
}