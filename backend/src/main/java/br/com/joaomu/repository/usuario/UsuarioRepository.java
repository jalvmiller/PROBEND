package br.com.joaomu.repository.usuario;

import br.com.joaomu.entity.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// Optional = objeto ou null,
// List, usado no QuestaoRepository = lista vazia ou com conteúdo
/*
    JpaRepository é
    uma interface mãe que engloba os métodos do CrudRepository
    e PagingAndSortingRepository.
    Métodos como .save(), .findById(), .findAll() e .delete()
    são gerados dinamicamente em tempo de execução pelo
    Spring Data JPA através de proxies do Hibernate
*/

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);
    Optional<Usuario> findByEmail(String email);

    // Retorna visitantes cuja conta foi criada antes de um determinado momento.
    // Usado pelo DatabaseSeeder.resetAndSeedDatabase() para limpeza de sessões expiradas.
    List<Usuario> findByVisitorTrueAndCriadoEmBefore(LocalDateTime threshold);
}

