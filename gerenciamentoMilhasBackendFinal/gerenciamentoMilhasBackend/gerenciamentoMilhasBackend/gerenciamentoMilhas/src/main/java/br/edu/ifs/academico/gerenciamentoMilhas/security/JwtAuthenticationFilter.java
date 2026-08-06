package br.edu.ifs.academico.gerenciamentoMilhas.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import br.edu.ifs.academico.gerenciamentoMilhas.service.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component

public class JwtAuthenticationFilter extends OncePerRequestFilter { // Garante que o filtro rode SÓ UMA VEZ por
                                                                    // requisição

    @Autowired
    private TokenService tokenService; // Nosso serviço que valida o token

    @Autowired
    private UserDetailsService userDetailsService; // O serviço do Spring (que o UsuarioServiceImpl implementa)

    // Este é o método principal do filtro.
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        // Pega o cabeçalho "Authorization" da requisição
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // Se não houver cabeçalho ou não começar com "Bearer ",
        // deixa a requisição seguir (provavelmente é login/registro)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extrai o token (remove o "Bearer ")
        jwt = authHeader.substring(7); // 7 é o tamanho de "Bearer "

        // Tenta extrair o e-mail (subject) de dentro do token
        userEmail = tokenService.extractUsername(jwt);

        // Se achou o e-mail E o usuário ainda não está autenticado...
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            // Verifica se o token é válido (não expirou e bate com o usuário)
            if (tokenService.isTokenValid(jwt, userDetails)) {

                // Se for válido, cria a "autenticação" para o Spring
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null, // Credenciais (senha) são nulas, pois já validamos pelo token
                        userDetails.getAuthorities());

                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request));

                // AUTENTICA O USUÁRIO!
                // Coloca o usuário no "Contexto de Segurança" do Spring.
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 12. Passa a requisição para o próximo filtro
        filterChain.doFilter(request, response);
    }
}
