package br.edu.ifs.academico.gerenciamentoMilhas.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Usuario;
import br.edu.ifs.academico.gerenciamentoMilhas.dto.LoginRequest;
import br.edu.ifs.academico.gerenciamentoMilhas.dto.LoginResponse;
import br.edu.ifs.academico.gerenciamentoMilhas.service.TokenService;
import br.edu.ifs.academico.gerenciamentoMilhas.service.UsuarioService;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/auth")
public class AutenticacaoController {

    @Autowired
    private UsuarioService usuarioService; // Nosso serviço de usuário

    @Autowired
    private TokenService tokenService; // Nosso serviço de token JWT

    @Autowired
    private PasswordEncoder passwordEncoder; // Essencial para o encode

    @Autowired
    private AuthenticationManager authenticationManager; // O Gerente de Autenticação do Spring

    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody Usuario novoUsuario) {
        // @RequestBody: Converte o JSON da requisição para um objeto Usuario

        // Chama o SERVIÇO para fazer a lógica (criptografar, salvar)
        Usuario usuarioSalvo = usuarioService.registrarNovoUsuario(novoUsuario);

        // Retorna uma resposta HTTP 201 Created
        return ResponseEntity.status(201).body(usuarioSalvo);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {

        // 1. Autenticação normal (Email e Senha)
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getSenha()));

        var userDetails = (UserDetails) auth.getPrincipal();
        String token = tokenService.generateToken(userDetails);

        // 2. Extração da Role real do banco de dados
        String role = userDetails.getAuthorities().stream()
                .map(grantedAuthority -> grantedAuthority.getAuthority())
                .findFirst()
                .orElse("ROLE_USER");

        // Se o frontend enviar um 'codigoAcesso', validamos se ele está correto
        // e se o usuário realmente possui permissão de ADMIN no banco.
        if (loginRequest.getCodigoAcesso() != null && !loginRequest.getCodigoAcesso().isEmpty()) {
            String codigoSecretoCorreto = "12345"; // Defina o código que desejar

            if (!loginRequest.getCodigoAcesso().equals(codigoSecretoCorreto) || !role.equals("ROLE_ADMIN")) {
                return ResponseEntity.status(403).body("Código de Admin inválido ou permissão insuficiente.");
            }
        }

        return ResponseEntity.ok(new LoginResponse(token, role));
    }

    @PostMapping("/recuperar-senha")
    public ResponseEntity<?> solicitarRecuperacao(@RequestParam String email) {
        var usuario = usuarioService.buscarPorEmail(email);
        if (usuario.isPresent()) {
            // Gera um token curto (ex: 15 min) para recuperação
            String token = tokenService.generateToken(usuario.get());
            System.out.println("Link de recuperação: http://localhost:3000/resetar-senha?token=" + token);
            return ResponseEntity.ok("E-mail de recuperação enviado (verifique o console/log).");
        }
        return ResponseEntity.status(404).body("Usuário não encontrado.");
    }

    @PostMapping("/resetar-senha")
    public ResponseEntity<?> resetarSenha(@RequestParam String token,
            @RequestBody java.util.Map<String, String> payload) {
        // O React vai enviar { "novaSenha": "123" }
        String novaSenha = payload.get("novaSenha");
        String email = tokenService.validateToken(token);

        if (email != null && !email.isEmpty() && novaSenha != null) {
            var usuarioOpt = usuarioService.buscarPorEmail(email);
            if (usuarioOpt.isPresent()) {
                var usuario = usuarioOpt.get();
                // Criptografa a nova senha antes de salvar
                usuario.setSenha(passwordEncoder.encode(novaSenha));
                usuarioService.registrarNovoUsuario(usuario);
                return ResponseEntity.ok("Senha alterada com sucesso!");
            }
        }
        return ResponseEntity.status(403).body("Token inválido ou erro nos dados.");
    }
}
