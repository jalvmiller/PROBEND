import { Component, OnInit, OnDestroy, Input, Output, EventEmitter, inject, signal, computed, Renderer2 } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { QuestaoService } from '../../services/questao.service';
import { AuthService } from '../../services/auth.service';
import { Comentario, Resolucao } from '../../models/questao.model';
import { ComentarioItemComponent } from './comentario-item.component';
import { KatexDirective } from '../../directives/katex.directive';
import { SplitResizerDirective } from '../../directives/split-resizer.directive';
import { AvatarComponent } from '../avatar/avatar.component';
import { EditorMathPaneComponent } from '../editor-complexo/editor-math-pane/editor-math-pane.component';
import { CodeMirrorEditorComponent } from '../editor-complexo/code-mirror-editor/code-mirror-editor.component';
import { PrismHighlightPipe } from '../../pipes/prism-highlight.pipe';
import {
  LINGUAGENS_SUPORTADAS,
  normalizarLinguagemPrism
} from '../../utils/prism-highlight.util';

export interface AlvoRespostaComentario {
  paiId: number;
  autorNome: string;
}

export type ModoComentario = 'ESCREVER' | 'MATEMATICA' | 'ALGORITMO';

@Component({
  selector: 'app-comentario-modal',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ComentarioItemComponent,
    KatexDirective,
    SplitResizerDirective,
    AvatarComponent,
    EditorMathPaneComponent,
    CodeMirrorEditorComponent,
    PrismHighlightPipe
  ],
  templateUrl: './comentario-modal.component.html',
  styleUrl: './comentario-modal.component.css'
})
export class ComentarioModalComponent implements OnInit, OnDestroy {
  @Input({ required: true }) resolucaoId!: number;
  @Input() nomeAutorResolucao: string = 'Membro da comunidade';
  @Input() resolucao: Resolucao | null = null;
  @Output() fechar = new EventEmitter<void>();

  private readonly questaoService = inject(QuestaoService);
  private readonly renderer = inject(Renderer2);
  public readonly authService = inject(AuthService);

  public readonly linguagens = LINGUAGENS_SUPORTADAS;

  public comentarios = signal<Comentario[]>([]);
  public carregando = signal<boolean>(true);
  public textoMarkdown = signal<string>('');
  public textoMatematica = signal<string>('');
  public codigoComentario = signal<string>('');
  public linguagemComentario = signal<string>('java');
  public modoComentario = signal<ModoComentario>('ESCREVER');
  public expandido = signal<boolean>(false);
  public enviando = signal<boolean>(false);
  public erro = signal<string>('');

  // Compositor sempre visível inicialmente, com botão de fold (recolher/expandir)
  public compositorRecolhido = signal<boolean>(false);
  public comentarioPaiAlvo = signal<AlvoRespostaComentario | null>(null);

  // Resizing dos 3 painéis dentro do modal-body-split
  public larguraResolucaoPct = signal<number>(38);
  public larguraEditorComentarioPct = signal<number>(50);
  public alturaCompositorPx = signal<number>(300);
  public redimensionando = signal<boolean>(false);

  private unlistenRowMove?: () => void;
  private unlistenRowUp?: () => void;

  public totalComentarios = computed<number>(() => this.contarComentariosRecursivo(this.comentarios()));

  public totalLinhasCodigo = computed<number>(() => {
    const val = this.codigoComentario();
    return val ? val.split('\n').length : 1;
  });

  public podeEnviar = computed(() => {
    if (this.enviando()) return false;
    const modo = this.modoComentario();
    if (modo === 'ESCREVER') return !!this.textoMarkdown().trim();
    if (modo === 'MATEMATICA') return !!this.textoMatematica().trim();
    return !!this.codigoComentario().trim();
  });

  public get linguagemResolucaoNormalizada(): string {
    return normalizarLinguagemPrism(this.resolucao?.linguagemCodigo);
  }

  ngOnInit(): void {
    this.carregarComentarios();
  }

  ngOnDestroy(): void {
    this.limparListenersVertical();
  }

  public alternarTelaCheia(): void {
    this.expandido.update(v => !v);
  }

  public alternarFoldCompositor(): void {
    this.compositorRecolhido.update(v => !v);
  }

  public abrirCompositorResposta(alvo: AlvoRespostaComentario): void {
    if (!this.authService.isAuthenticated()) return;
    this.comentarioPaiAlvo.set(alvo);
    this.compositorRecolhido.set(false);
  }

  public cancelarAlvoResposta(): void {
    this.comentarioPaiAlvo.set(null);
  }

  /**
   * Inicia o redimensionamento vertical (altura) entre a lista de comentários e o compositor.
   */
  public iniciarResizeCompositor(event: MouseEvent): void {
    event.preventDefault();
    const startY = event.clientY;
    const alturaInicial = this.alturaCompositorPx();
    this.redimensionando.set(true);

    this.renderer.setStyle(document.body, 'cursor', 'row-resize');
    this.renderer.setStyle(document.body, 'userSelect', 'none');

    this.unlistenRowMove = this.renderer.listen('window', 'mousemove', (moveEvent: MouseEvent) => {
      const deltaY = startY - moveEvent.clientY;
      const maxAltura = Math.max(260, Math.floor(window.innerHeight * 0.68));
      const novaAltura = Math.min(maxAltura, Math.max(190, alturaInicial + deltaY));
      this.alturaCompositorPx.set(novaAltura);
    });

    this.unlistenRowUp = this.renderer.listen('window', 'mouseup', () => {
      this.redimensionando.set(false);
      this.limparListenersVertical();
    });
  }

  private limparListenersVertical(): void {
    this.renderer.removeStyle(document.body, 'cursor');
    this.renderer.removeStyle(document.body, 'userSelect');
    this.unlistenRowMove?.();
    this.unlistenRowUp?.();
    this.unlistenRowMove = undefined;
    this.unlistenRowUp = undefined;
  }

  public carregarComentarios(): void {
    this.carregando.set(true);
    this.questaoService.listarComentarios(this.resolucaoId).subscribe({
      next: (lista) => {
        this.comentarios.set(lista);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Erro ao carregar comentários.');
        this.carregando.set(false);
      }
    });
  }

  public enviarComentario(conteudo?: string, paiId?: number | null): void {
    let texto = '';
    const targetPaiId = paiId !== undefined ? paiId : (this.comentarioPaiAlvo()?.paiId ?? null);

    if (conteudo !== undefined) {
      texto = conteudo.trim();
    } else if (this.modoComentario() === 'ESCREVER') {
      texto = this.textoMarkdown().trim();
    } else if (this.modoComentario() === 'MATEMATICA') {
      texto = this.textoMatematica().trim();
    } else {
      const codigo = this.codigoComentario().trim();
      if (!codigo) return;
      texto = `\`\`\`${this.linguagemComentario()}\n${codigo}\n\`\`\``;
    }

    if (!texto || this.enviando()) return;

    this.enviando.set(true);
    this.questaoService.postarComentario(this.resolucaoId, texto, targetPaiId).subscribe({
      next: (salvo) => {
        if (salvo.paiId) {
          this.comentarios.update(atuais => this.inserirRespostaNaArvore(atuais, salvo));
        } else {
          this.comentarios.update(atuais => [...atuais, salvo]);
        }
        this.textoMarkdown.set('');
        this.textoMatematica.set('');
        this.codigoComentario.set('');
        this.comentarioPaiAlvo.set(null);
        this.enviando.set(false);
      },
      error: () => {
        alert('Erro ao enviar comentário.');
        this.enviando.set(false);
      }
    });
  }

  /**
   * Insere de forma imutável a nova resposta no nó pai correspondente da árvore.
   */
  private inserirRespostaNaArvore(lista: Comentario[], novaResposta: Comentario): Comentario[] {
    return lista.map(c => {
      if (c.id === novaResposta.paiId) {
        return {
          ...c,
          respostas: [...(c.respostas || []), novaResposta]
        };
      }
      if (c.respostas && c.respostas.length > 0) {
        return {
          ...c,
          respostas: this.inserirRespostaNaArvore(c.respostas, novaResposta)
        };
      }
      return c;
    });
  }

  private contarComentariosRecursivo(lista: Comentario[]): number {
    if (!lista || lista.length === 0) return 0;
    return lista.reduce((acc, c) => acc + 1 + this.contarComentariosRecursivo(c.respostas || []), 0);
  }

  public onBackdropClick(event: MouseEvent): void {
    if ((event.target as HTMLElement).classList.contains('modal-backdrop')) {
      this.fechar.emit();
    }
  }
}
