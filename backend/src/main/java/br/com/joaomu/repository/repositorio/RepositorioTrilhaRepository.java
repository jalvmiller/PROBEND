package br.com.joaomu.repository.repositorio;

import br.com.joaomu.entity.repositorio.RepositorioTrilha;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepositorioTrilhaRepository extends JpaRepository<RepositorioTrilha, Long> {

    @EntityGraph(attributePaths = {"trilha", "trilha.autor"})
    List<RepositorioTrilha> findByRepositorioIdOrderByAdicionadoEmDesc(Long repositorioId);

    Optional<RepositorioTrilha> findByRepositorioIdAndTrilhaId(Long repositorioId, Long trilhaId);

    boolean existsByRepositorioIdAndTrilhaId(Long repositorioId, Long trilhaId);

    long countByRepositorioId(Long repositorioId);
}
