package br.com.joaomu.repository.repositorio;

import br.com.joaomu.entity.repositorio.Repositorio;
import br.com.joaomu.entity.repositorio.VisibilidadeRepositorio;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepositorioRepository extends JpaRepository<Repositorio, Long> {

    @EntityGraph(attributePaths = {"criador"})
    List<Repositorio> findByVisibilidadeOrderByCriadoEmDesc(VisibilidadeRepositorio visibilidade);

    @EntityGraph(attributePaths = {"criador"})
    @Query("""
            SELECT DISTINCT r FROM Repositorio r
            LEFT JOIN r.membros m
            WHERE r.criador.id = :usuarioId OR m.usuario.id = :usuarioId
            ORDER BY r.criadoEm DESC
            """)
    List<Repositorio> listarDoUsuarioOuMembro(@Param("usuarioId") Long usuarioId);

    @EntityGraph(attributePaths = {"criador"})
    Optional<Repositorio> findBySlug(String slug);

    @EntityGraph(attributePaths = {"criador"})
    Optional<Repositorio> findByTokenCompartilhamento(String tokenCompartilhamento);

    @EntityGraph(attributePaths = {"criador"})
    Optional<Repositorio> findWithCriadorById(Long id);

    boolean existsBySlug(String slug);

    boolean existsByTokenCompartilhamento(String tokenCompartilhamento);
}
