package br.edu.ifs.academico.gerenciamentoMilhas.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Aquisicao;
import br.edu.ifs.academico.gerenciamentoMilhas.service.RelatorioService;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    @Autowired
    private RelatorioService relatorioService;

    @GetMapping("/csv")
    public ResponseEntity<byte[]> baixarCsv(Principal principal) {
        String emailUsuario = principal.getName();
        byte[] arquivo = relatorioService.gerarRelatorioCsv(emailUsuario);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=relatorio_compras.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(arquivo);
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> baixarPdf(Principal principal) {
        String emailUsuario = principal.getName();
        byte[] arquivo = relatorioService.gerarRelatorioPdf(emailUsuario);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=relatorio_compras.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(arquivo);
    }

    @GetMapping("/compras")
    public ResponseEntity<List<Aquisicao>> listarCompras(Principal principal) {
        String emailUsuario = principal.getName();
        // Este método devolve a lista de objetos que o React usa para montar a tabela
        List<Aquisicao> lista = relatorioService.listarComprasAprovadas(emailUsuario);
        return ResponseEntity.ok(lista);
    }
}