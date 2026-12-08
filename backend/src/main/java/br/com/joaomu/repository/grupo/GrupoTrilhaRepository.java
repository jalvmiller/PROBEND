package br.com.joaomu.repository.grupo;

import br.com.joaomu.entity.grupo.GrupoTrilha;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GrupoTrilhaRepository extends JpaRepository<GrupoTrilha, Long> {

    @EntityGraph(attributePaths = {"trilha", "trilha.autor"})
    List<GrupoTrilha> findByGrupoIdOrderByAtribuidaEmDesc(Long grupoId);

    Optional<GrupoTrilha> findByGrupoIdAndTrilhaId(Long grupoId, Long trilhaId);

    boolean existsByGrupoIdAndTrilhaId(Long grupoId, Long trilhaId);

    long countByGrupoId(Long grupoId);
}
