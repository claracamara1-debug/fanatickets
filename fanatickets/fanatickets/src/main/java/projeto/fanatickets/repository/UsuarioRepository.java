package projeto.fanatickets.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import projeto.fanatickets.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Usuario findByEmailAndSenha(String email, String senha);
    Usuario findByEmail(String email);
}