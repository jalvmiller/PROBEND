import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Questao, getDificuldadeTexto, getDificuldadeClasse } from '../../../models/questao.model';
import { KatexDirective } from '../../../directives/katex.directive';
import { AvatarComponent } from '../../../components/avatar/avatar.component';
import { IconComponent } from '../../../components/icon/icon.component';
import { PrismHighlightPipe } from '../../../pipes/prism-highlight.pipe';
import { normalizarLinguagemPrism } from '../../../utils/prism-highlight.util';
import { exportarResolucaoPdf } from '../../../utils/pdf-export.util';

@Component({
  selector: 'app-questao-enunciado-artigo',
  standalone: true,
  imports: [CommonModule, RouterLink, KatexDirective, AvatarComponent, IconComponent, PrismHighlightPipe],
  templateUrl: './questao-enunciado-artigo.component.html',
  styleUrl: './questao-enunciado-artigo.component.css'
})
export class QuestaoEnunciadoArtigoComponent {
  @Input() questao!: Questao;
  @Input() isUpvoted: boolean = false;
  @Input() upvotesCount: number = 0;
  @Input() isAutor: boolean = false;

  @Output() upvote = new EventEmitter<void>();
  @Output() alternarSolucionada = new EventEmitter<void>();

  public readonly getDificuldadeTexto = getDificuldadeTexto;
  public readonly getDificuldadeClasse = getDificuldadeClasse;
  public exportandoPdf = false;

  public get linguagemNormalizada(): string {
    return normalizarLinguagemPrism(this.questao?.linguagemCodigo);
  }

  public getTagsArray(tags: any): string[] {
    if (!tags) return [];
    if (Array.isArray(tags)) return tags;
    if (typeof tags === 'string') {
      return tags.split(',').map((t: string) => t.trim()).filter(Boolean);
    }
    return [];
  }

  public async baixarEnunciadoPdf(): Promise<void> {
    if (!this.questao || this.exportandoPdf) return;

    const partes: string[] = [];
    if (this.questao.enunciado?.trim()) {
      partes.push(this.questao.enunciado.trim());
    }
    if (this.questao.imagemUrl) {
      partes.push(`![Diagrama da questão](${this.questao.imagemUrl})`);
    }
    if (this.questao.trechoCodigo?.trim()) {
      const lang = this.linguagemNormalizada;
      partes.push(`\`\`\`${lang}\n${this.questao.trechoCodigo.trim()}\n\`\`\``);
    }
    if (this.questao.fonte?.trim()) {
      partes.push(`> **Fonte:** ${this.questao.fonte.trim()}`);
    }

    const conteudoPdf = partes.join('\n\n');
    if (!conteudoPdf) return;

    try {
      this.exportandoPdf = true;
      const autorNome = this.questao.autor?.nome || this.questao.autor?.username || 'Autor';
      const tituloDoc = this.questao.titulo || `${this.questao.materia}${this.questao.assunto ? ' — ' + this.questao.assunto : ''}` || 'Enunciado Probend';
      await exportarResolucaoPdf(conteudoPdf, {
        titulo: tituloDoc,
        autor: autorNome,
        subtitulo: this.questao.materia,
        data: this.questao.dataInsercao
      });
    } catch (err) {
      console.error('Erro ao exportar enunciado como PDF:', err);
      alert('Não foi possível exportar o enunciado em PDF.');
    } finally {
      this.exportandoPdf = false;
    }
  }
}
