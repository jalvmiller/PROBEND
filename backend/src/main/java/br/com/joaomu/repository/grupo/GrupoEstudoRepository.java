package br.com.joaomu.repository.grupo;

import br.com.joaomu.entity.grupo.GrupoEstudo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GrupoEstudoRepository extends JpaRepository<GrupoEstudo, Long> {

    @EntityGraph(attributePaths = {"lider"})
    @Query("""
            SELECT DISTINCT g FROM GrupoEstudo g
            LEFT JOIN g.membros m
            WHERE g.lider.id = :usuarioId OR m.usuario.id = :usuarioId
            ORDER BY g.criadoEm DESC
            """)
    List<GrupoEstudo> listarDoUsuario(@Param("usuarioId") Long usuarioId);

    @EntityGraph(attributePaths = {"lider"})
    Optional<GrupoEstudo> findWithLiderById(Long id);

    @EntityGraph(attributePaths = {"lider"})
    Optional<GrupoEstudo> findByCodigoConvite(String codigoConvite);

    boolean existsByCodigoConvite(String codigoConvite);
}
