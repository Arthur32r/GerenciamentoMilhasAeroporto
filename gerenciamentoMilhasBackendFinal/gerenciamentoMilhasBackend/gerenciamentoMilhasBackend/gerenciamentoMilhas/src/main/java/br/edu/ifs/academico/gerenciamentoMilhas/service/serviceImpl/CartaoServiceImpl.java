package br.edu.ifs.academico.gerenciamentoMilhas.service.serviceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Cartao;
import br.edu.ifs.academico.gerenciamentoMilhas.Entity.ProgramaPontos;
import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Usuario;
import br.edu.ifs.academico.gerenciamentoMilhas.repository.CartaoRepository;
import br.edu.ifs.academico.gerenciamentoMilhas.repository.ProgramaPontosRepository;
import br.edu.ifs.academico.gerenciamentoMilhas.repository.UsuarioRepository;
import br.edu.ifs.academico.gerenciamentoMilhas.service.CartaoService;

@Service
public class CartaoServiceImpl implements CartaoService {

    @Autowired
    private CartaoRepository cartaoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProgramaPontosRepository programaRepository;

    @Override
    public Cartao criarCartao(Cartao cartao, String usuarioEmail) {
        Usuario usuario = usuarioRepository.findByEmail(usuarioEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario não encontrado"));

        // Adicione esta verificação de nulidade extra
        if (cartao.getPrograma() != null && cartao.getPrograma().getId() != null) {
            Long programaId = cartao.getPrograma().getId();
            ProgramaPontos programa = programaRepository.findById(programaId)
                    .orElseThrow(() -> new RuntimeException("Programa não encontrado!"));
            cartao.setPrograma(programa);
        } else {
            cartao.setPrograma(null); // Garante que não tente buscar se for nulo
        }

        cartao.setUsuario(usuario);
        return cartaoRepository.save(cartao);
    }

    @Override
    public List<Cartao> listarCartoesPorUsuario(String usuarioEmail) {
        Usuario usuario = usuarioRepository.findByEmail(usuarioEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario não encontrado"));
        return usuario.getCartoes();
    }
}