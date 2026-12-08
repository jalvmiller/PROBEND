package br.com.joaomu.repository.repositorio;

import br.com.joaomu.entity.repositorio.RepositorioQuestao;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepositorioQuestaoRepository extends JpaRepository<RepositorioQuestao, Long> {

    @EntityGraph(attributePaths = {"questao", "questao.autor"})
    List<RepositorioQuestao> findByRepositorioIdOrderByAdicionadoEmDesc(Long repositorioId);

    Optional<RepositorioQuestao> findByRepositorioIdAndQuestaoId(Long repositorioId, Long questaoId);

    boolean existsByRepositorioIdAndQuestaoId(Long repositorioId, Long questaoId);

    long countByRepositorioId(Long repositorioId);
}
