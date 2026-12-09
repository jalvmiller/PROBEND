import {
  AfterViewInit,
  ChangeDetectorRef,
  Component,
  ElementRef,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  Output,
  SimpleChanges,
  ViewChild,
  inject
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { KatexDirective } from '../../../directives/katex.directive';
import { exportarResolucaoPdf, formatarDataDocumento } from '../../../utils/pdf-export.util';
import { IconComponent } from '../../icon/icon.component';

@Component({
  selector: 'app-editor-documento-preview',
  standalone: true,
  imports: [CommonModule, FormsModule, KatexDirective, IconComponent],
  templateUrl: './editor-documento-preview.component.html',
  styleUrl: './editor-documento-preview.component.css'
})
export class EditorDocumentoPreviewComponent implements AfterViewInit, OnChanges, OnDestroy {
  @Input() conteudo: string = '';
  @Input() trechoCodigo: string = '';
  @Input() linguagemCodigo: string = 'java';
  @Input() titulo: string = '';
  @Input() subtitulo: string = '';
  @Input() autorExibicao: string = 'Você';

  @Input() paginas: string[] = [''];
  @Input() paginaAtualIndex: number = 0;
  @Input() modoVisualizacao: 'DOCUMENTO' | 'CORRIDO' = 'DOCUMENTO';

  @Output() paginaAtualIndexChange = new EventEmitter<number>();
  @Output() modoVisualizacaoChange = new EventEmitter<'DOCUMENTO' | 'CORRIDO'>();
  @Output() adicionarPagina = new EventEmitter<void>();
  @Output() conteudoChange = new EventEmitter<string>();

  @ViewChild('folhaDocumento') folhaDocumentoRef?: ElementRef<HTMLElement>;
  @ViewChild('corpoFolha') corpoFolhaRef?: ElementRef<HTMLElement>;
  @ViewChild('probeLimiteA4') probeLimiteA4Ref?: ElementRef<HTMLElement>;

  private readonly cdr = inject(ChangeDetectorRef);
  private resizeObserver?: ResizeObserver;

  public exportandoPdf = false;
  public readonly dataDocumento = formatarDataDocumento();

  // Título customizado apenas para o cabeçalho do PDF final (sem persistência no BD)
  public tituloPdfCustomizado: string | null = null;

  // Aviso visual quando o conteúdo da página ativa ultrapassa o limite físico A4 (297mm)
  public ultrapassouLimitePagina = false;

  // Controle de redimensionamento interativo de imagens clicadas no preview
  public imagemSelecionadaUrl: string | null = null;
  public imagemSelecionadaLargura: string = '100%';
  public readonly opcoesLarguraImagem = [
    { valor: '25%', rotulo: '25%' },
    { valor: '50%', rotulo: '50%' },
    { valor: '75%', rotulo: '75%' },
    { valor: '100%', rotulo: '100%' },
    { valor: 'full', rotulo: 'Página cheia' }
  ] as const;

  public get tituloDocumentoPdf(): string {
    if (this.tituloPdfCustomizado !== null) {
      return this.tituloPdfCustomizado;
    }
    return this.titulo || 'Resolução Probend';
  }

  public onTituloPdfChange(valor: string): void {
    this.tituloPdfCustomizado = valor;
  }

  ngAfterViewInit(): void {
    this.observarFolha();
    this.verificarLimitePagina();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['conteudo'] || changes['paginas'] || changes['paginaAtualIndex'] || changes['modoVisualizacao']) {
      setTimeout(() => {
        this.observarFolha();
        this.verificarLimitePagina();
      }, 60);
    }
  }

  ngOnDestroy(): void {
    this.resizeObserver?.disconnect();
  }

  private observarFolha(): void {
    const corpo = this.corpoFolhaRef?.nativeElement;
    const folha = this.folhaDocumentoRef?.nativeElement;
    if ((!corpo && !folha) || typeof ResizeObserver === 'undefined') return;
    this.resizeObserver?.disconnect();
    this.resizeObserver = new ResizeObserver(() => this.verificarLimitePagina());
    if (corpo) this.resizeObserver.observe(corpo);
    if (folha) this.resizeObserver.observe(folha);
  }

  private verificarLimitePagina(): void {
    const corpo = this.corpoFolhaRef?.nativeElement;
    const probe = this.probeLimiteA4Ref?.nativeElement;
    if (!corpo || !probe || this.modoVisualizacao !== 'DOCUMENTO') {
      if (this.ultrapassouLimitePagina) {
        this.ultrapassouLimitePagina = false;
        this.cdr.markForCheck();
      }
      return;
    }

    // Mede a posição real do fim do conteúdo contra a régua CSS física (297mm - 14mm de margem inferior)
    const limiteUtilPx = probe.getBoundingClientRect().height;
    const fimConteudoPx = corpo.offsetTop + corpo.scrollHeight;
    const excedeu = limiteUtilPx > 0 && fimConteudoPx > limiteUtilPx + 2;

    if (excedeu !== this.ultrapassouLimitePagina) {
      this.ultrapassouLimitePagina = excedeu;
      this.cdr.markForCheck();
    }
  }

  public get totalPaginas(): number {
    return this.paginas.length;
  }

  public get conteudoPaginaAtiva(): string {
    const idx = Math.min(Math.max(this.paginaAtualIndex, 0), this.paginas.length - 1);
    return this.paginas[idx] || '';
  }

  public alternarModoVisualizacao(modo: 'DOCUMENTO' | 'CORRIDO'): void {
    this.modoVisualizacao = modo;
    this.modoVisualizacaoChange.emit(modo);
  }

  public proximaPagina(): void {
    if (this.paginaAtualIndex < this.totalPaginas - 1) {
      this.paginaAtualIndex++;
      this.paginaAtualIndexChange.emit(this.paginaAtualIndex);
    }
  }

  public paginaAnterior(): void {
    if (this.paginaAtualIndex > 0) {
      this.paginaAtualIndex--;
      this.paginaAtualIndexChange.emit(this.paginaAtualIndex);
    }
  }

  public irParaPagina(index: number): void {
    if (index >= 0 && index < this.totalPaginas) {
      this.paginaAtualIndex = index;
      this.paginaAtualIndexChange.emit(this.paginaAtualIndex);
    }
  }

  public async baixarPdfDocumento(): Promise<void> {
    if (!this.conteudo.trim() && !this.trechoCodigo.trim()) {
      return;
    }

    let conteudoParaExportar = this.conteudo.trim();
    if (!conteudoParaExportar && this.trechoCodigo.trim()) {
      conteudoParaExportar = '```' + this.linguagemCodigo + '\n' + this.trechoCodigo + '\n```';
    }

    try {
      this.exportandoPdf = true;
      await exportarResolucaoPdf(this.paginas, {
        titulo: this.tituloDocumentoPdf.trim() || 'Resolução Probend',
        autor: this.autorExibicao,
        subtitulo: this.subtitulo,
        data: this.dataDocumento
      });
    } catch (err) {
      console.error('Erro ao gerar PDF da resolução:', err);
      alert('Não foi possível iniciar a exportação para PDF.');
    } finally {
      this.exportandoPdf = false;
    }
  }

  public onPreviewClick(event: MouseEvent): void {
    const target = event.target as HTMLElement | null;
    if (target && target.tagName === 'IMG' && target.classList.contains('doc-figure-img')) {
      const img = target as HTMLImageElement;
      const src = img.getAttribute('data-img-src') || img.getAttribute('src');
      if (src) {
        this.imagemSelecionadaUrl = src;
        this.imagemSelecionadaLargura = img.getAttribute('data-img-size') || img.style.width || '100%';
        return;
      }
    }
  }

  public fecharBarraImagem(): void {
    this.imagemSelecionadaUrl = null;
  }

  public aplicarLarguraImagem(largura: string): void {
    if (!this.imagemSelecionadaUrl || !this.conteudo) return;

    const urlAlvo = this.imagemSelecionadaUrl;
    const regex = /!\[(.*?)\]\((.*?)\)(?:\{width=[^}]+\})?/g;
    let alterado = false;

    const novoConteudo = this.conteudo.replace(regex, (match, rawAlt: string, rawUrl: string) => {
      if (rawUrl.trim() !== urlAlvo) {
        return match;
      }
      alterado = true;
      let altLimpo = String(rawAlt || '').trim();
      if (altLimpo.includes('|')) {
        const idx = altLimpo.lastIndexOf('|');
        const sufixo = altLimpo.slice(idx + 1).trim();
        if (/^(full|\d{1,4}(%|px))$/i.test(sufixo)) {
          altLimpo = altLimpo.slice(0, idx).trim();
        }
      }

      if (largura === '100%') {
        return `![${altLimpo}](${rawUrl.trim()})`;
      }
      return `![${altLimpo}|${largura}](${rawUrl.trim()})`;
    });

    if (alterado) {
      this.imagemSelecionadaLargura = largura;
      this.conteudo = novoConteudo;
      this.conteudoChange.emit(novoConteudo);
      setTimeout(() => this.verificarLimitePagina(), 80);
    }
  }
}
