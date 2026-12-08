package br.com.joaomu.repository.upvotes;

import br.com.joaomu.entity.questao.Questao;
import br.com.joaomu.entity.resolucao.Resolucao;
import br.com.joaomu.entity.upvotes.Upvote;
import br.com.joaomu.entity.usuario.Usuario;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;

public interface UpvoteRepository extends JpaRepository<Upvote, Long> {
    // Buscar se existe um upvote do Usuário para uma questão X
    Optional<Upvote> findByUsuarioAndQuestao(Usuario usuario, Questao questao);

    // Buscar se existe upvote do usuário para resolução Y
    Optional<Upvote> findByUsuarioAndResolucao(Usuario usuario, Resolucao resolucao);

    // Buscar todos os upvotes de um usuário
    List<Upvote> findByUsuario(Usuario usuario);

    // Queries dedicadas por tipo — evita buscar todos e filtrar em memória
    List<Upvote> findByUsuarioAndQuestaoIsNotNull(Usuario usuario);

    List<Upvote> findByUsuarioAndResolucaoIsNotNull(Usuario usuario);
}
