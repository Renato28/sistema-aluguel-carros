package br.com.aluguelcarros.repository;

import br.com.aluguelcarros.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

   Optional<Usuario> findByEmail(String email);

   Optional<Usuario> findByEmailAndAtivoTrue(String email);

   boolean existsByEmail(String email);
}
