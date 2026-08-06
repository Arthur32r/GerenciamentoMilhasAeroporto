package br.edu.ifs.academico.gerenciamentoMilhas.service.serviceImpl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Usuario;
import br.edu.ifs.academico.gerenciamentoMilhas.repository.UsuarioRepository;
import br.edu.ifs.academico.gerenciamentoMilhas.service.UsuarioService;

@Service
public class UsuarioServiceImpl implements UsuarioService, UserDetailsService {

    @Autowired
    public UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Usuario registrarNovoUsuario(Usuario usuario) {
        // Verificamos se a senha já parece estar criptografada (BCrypt começa com $2a$)
        if (!usuario.getSenha().startsWith("$2a$")) {
            String senhaCriptografada = passwordEncoder.encode(usuario.getSenha());
            usuario.setSenha(senhaCriptografada);
        }

        return usuarioRepository.save(usuario);
    }

    @Override
    public Optional<Usuario> buscarUsuario(Long id) {
        return usuarioRepository.findById(id);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        // Apenas repassa a chamada para o nosso método customizado
        return usuarioRepository.findByEmail(email);
    }

    @Override
    public List<Usuario> listarUsuario() {
        // Apenas repassa a chamada para o repositório
        return usuarioRepository.findAll();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Usamos nosso método do repositório
        Optional<Usuario> usuario = usuarioRepository.findByEmail(username);

        // Se não encontrar, lança uma exceção que o Spring entende
        return usuario.orElseThrow(
                () -> new UsernameNotFoundException("Usuário não encontrado com o email: " + username));
    }

}
