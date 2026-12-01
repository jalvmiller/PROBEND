import { Pipe, PipeTransform, inject } from '@angular/core';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { destacarCodigoPrism } from '../utils/prism-highlight.util';

/**
 * Pipe puro que destaca trechos de código com PrismJS e retorna SafeHtml memorizado.
 */
@Pipe({
  name: 'prismHighlight',
  standalone: true
})
export class PrismHighlightPipe implements PipeTransform {
  private readonly sanitizer = inject(DomSanitizer);

  transform(codigo: string | null | undefined, linguagem?: string | null): SafeHtml {
    if (!codigo) return '';
    const html = destacarCodigoPrism(codigo, linguagem);
    return this.sanitizer.bypassSecurityTrustHtml(html);
  }
}
