package br.edu.ifs.academico.gerenciamentoMilhas.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Cartao;
import br.edu.ifs.academico.gerenciamentoMilhas.service.CartaoService;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/cartoes")
public class CartaoController {

    @Autowired
    private CartaoService cartaoService;

    @PostMapping
    public ResponseEntity<?> criarCartao(@RequestBody Cartao novoCartao, Principal principal) {
        // Proteção: Se o principal for nulo, o usuário não está autenticado
        // corretamente
        if (principal == null) {
            return ResponseEntity.status(401).body("Usuário não autenticado no sistema.");
        }

        try {
            String emailUsuario = principal.getName();
            Cartao cartaoSalvo = cartaoService.criarCartao(novoCartao, emailUsuario);
            return ResponseEntity.status(201).body(cartaoSalvo);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao salvar cartão: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Cartao>> listarCartoes(
            Principal principal // Injeta o usuário logado
    ) {
        // Pega o e-mail do usuário
        String emailUsuario = principal.getName();

        // Chama o serviço para buscar a lista
        List<Cartao> cartoes = cartaoService.listarCartoesPorUsuario(emailUsuario);

        // Retorna 200 OK com a lista
        return ResponseEntity.ok(cartoes);
    }

}
