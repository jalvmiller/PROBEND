package br.com.joaomu.repository.grupo;

import br.com.joaomu.entity.grupo.GrupoMembro;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GrupoMembroRepository extends JpaRepository<GrupoMembro, Long> {

    @EntityGraph(attributePaths = {"usuario"})
    List<GrupoMembro> findByGrupoIdOrderByEntrouEmAsc(Long grupoId);

    Optional<GrupoMembro> findByGrupoIdAndUsuarioId(Long grupoId, Long usuarioId);

    boolean existsByGrupoIdAndUsuarioId(Long grupoId, Long usuarioId);

    long countByGrupoId(Long grupoId);
}
