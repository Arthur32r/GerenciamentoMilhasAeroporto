package br.edu.ifs.academico.gerenciamentoMilhas.Entity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "user_Usuarioq", schema = "public")
public class Usuario implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private long id;
    @Column(name = "user_name")
    private String nome;

    @Column(name = "user_email")
    private String email;

    @Column(name = "user_senha")
    private String senha;

    @Column(name = "user_role")
    private String role;

    @JsonIgnore
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Cartao> cartoes = new ArrayList<>();

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Se o campo role estiver nulo no banco, assume ROLE_USER por segurança
        String permissao = (this.role != null) ? this.role : "ROLE_USER";
        return List.of(new SimpleGrantedAuthority(permissao));
    }

    @Override
    public String getPassword() {
        // Deve retornar a SENHA do usuário
        return this.senha;
    }

    @Override
    public String getUsername() {
        // Deve retornar o campo usado para LOGIN (o EMAIL)
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        // Deve retornar 'true' se a conta não expirou
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        // Deve retornar 'true' se a conta não estiver bloqueada
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        // Deve retornar 'true' se as credenciais não expiraram
        return true;
    }

    @Override
    public boolean isEnabled() {
        // Deve retornar 'true' se a conta estiver ATIVADA
        return true;
    }
}
