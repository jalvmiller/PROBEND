package br.com.joaomu.repository.repositorio;

import br.com.joaomu.entity.repositorio.RepositorioMembro;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepositorioMembroRepository extends JpaRepository<RepositorioMembro, Long> {

    @EntityGraph(attributePaths = {"usuario"})
    List<RepositorioMembro> findByRepositorioIdOrderByAdicionadoEmAsc(Long repositorioId);

    Optional<RepositorioMembro> findByRepositorioIdAndUsuarioId(Long repositorioId, Long usuarioId);

    boolean existsByRepositorioIdAndUsuarioId(Long repositorioId, Long usuarioId);

    long countByRepositorioId(Long repositorioId);
}
