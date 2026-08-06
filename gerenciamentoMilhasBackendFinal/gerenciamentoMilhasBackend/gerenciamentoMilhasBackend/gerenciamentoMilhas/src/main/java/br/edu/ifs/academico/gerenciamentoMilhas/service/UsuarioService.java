package br.edu.ifs.academico.gerenciamentoMilhas.service;

import java.util.List;
import java.util.Optional;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Usuario;

public interface UsuarioService {
    Usuario registrarNovoUsuario(Usuario usuario);

    Optional<Usuario> buscarUsuario(Long id);

    Optional<Usuario> buscarPorEmail(String email);

    List<Usuario> listarUsuario();
}
