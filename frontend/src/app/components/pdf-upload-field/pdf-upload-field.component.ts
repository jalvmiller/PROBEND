import { Component, EventEmitter, Input, Output, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { QuestaoService } from '../../services/questao.service';

export interface PdfUploadFeedback {
  tipo: 'sucesso' | 'erro';
  texto: string;
}

@Component({
  selector: 'app-pdf-upload-field',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="pdf-upload-field">
      @if (label) {
        <label class="pdf-upload-label" [attr.for]="inputId">{{ label }}</label>
      }

      <div class="pdf-upload-row">
        <input
          type="file"
          [id]="inputId"
          accept="application/pdf"
          (change)="onFileSelected($event)"
          [disabled]="enviando() || disabled"
          class="pdf-upload-input"
        />

        <label
          [attr.for]="inputId"
          class="pdf-upload-btn"
          [class.is-disabled]="enviando() || disabled"
        >
          @if (enviando()) {
            <span>Enviando PDF...</span>
          } @else {
            <span>📄 {{ pdfUrl ? 'Trocar PDF Anexo' : 'Anexar PDF do Computador' }}</span>
          }
        </label>

        @if (pdfUrl) {
          <a
            [href]="pdfUrl"
            target="_blank"
            rel="noopener noreferrer"
            class="pdf-upload-link"
          >
            Visualizar PDF
          </a>
          <button
            type="button"
            class="pdf-upload-remove"
            (click)="remover()"
            [disabled]="enviando() || disabled"
            title="Remover PDF anexo"
          >
            Remover
          </button>
        }
      </div>
    </div>
  `,
  styles: [`
    .pdf-upload-field {
      display: flex;
      flex-direction: column;
      gap: 0.45rem;
    }

    .pdf-upload-label {
      font-size: 0.8125rem;
      font-weight: 600;
      color: var(--text-secondary);
    }

    .pdf-upload-row {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: 0.65rem;
    }

    .pdf-upload-input {
      display: none;
    }

    .pdf-upload-btn {
      display: inline-flex;
      align-items: center;
      gap: 0.4rem;
      padding: 0.45rem 0.85rem;
      border-radius: var(--radius-sm, 4px);
      border: 1px solid var(--border-default);
      background-color: var(--bg-surface-raised);
      color: var(--text-primary);
      font-size: 0.8rem;
      font-weight: 600;
      cursor: pointer;
      transition: border-color 0.15s ease, background-color 0.15s ease;
    }

    .pdf-upload-btn:hover:not(.is-disabled) {
      border-color: var(--accent-amber);
    }

    .pdf-upload-btn.is-disabled {
      opacity: 0.55;
      pointer-events: none;
    }

    .pdf-upload-link {
      font-size: 0.8rem;
      font-weight: 600;
      color: var(--accent-blue, #38bdf8);
      text-decoration: none;
    }

    .pdf-upload-link:hover {
      text-decoration: underline;
    }

    .pdf-upload-remove {
      padding: 0.25rem 0.6rem;
      border-radius: var(--radius-sm, 4px);
      border: 1px solid var(--border-subtle);
      background: transparent;
      color: var(--text-secondary);
      font-size: 0.75rem;
      font-weight: 600;
      cursor: pointer;
    }

    .pdf-upload-remove:hover:not(:disabled) {
      border-color: var(--accent-rose, #f43f5e);
      color: var(--accent-rose, #f43f5e);
    }
  `]
})
export class PdfUploadFieldComponent {
  @Input() inputId = 'pdf-upload-field';
  @Input() label = 'Arquivo PDF Anexo à Questão (Opcional)';
  @Input() pdfUrl = '';
  @Input() disabled = false;

  @Output() pdfUrlChange = new EventEmitter<string>();
  @Output() uploadingChange = new EventEmitter<boolean>();
  @Output() feedback = new EventEmitter<PdfUploadFeedback>();

  private readonly questaoService = inject(QuestaoService);
  public enviando = signal<boolean>(false);

  public onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;

    const file = input.files[0];
    input.value = '';

    if (file.type !== 'application/pdf' && !file.name.toLowerCase().endsWith('.pdf')) {
      this.feedback.emit({ tipo: 'erro', texto: 'Apenas arquivos PDF são permitidos.' });
      return;
    }

    this.enviando.set(true);
    this.uploadingChange.emit(true);

    this.questaoService.uploadArquivoPdf(file).subscribe({
      next: (res) => {
        this.enviando.set(false);
        this.uploadingChange.emit(false);
        this.pdfUrlChange.emit(res.url);
        this.feedback.emit({ tipo: 'sucesso', texto: 'PDF anexado à questão com sucesso!' });
      },
      error: (err) => {
        console.error('Erro no upload de PDF:', err);
        this.enviando.set(false);
        this.uploadingChange.emit(false);
        this.feedback.emit({ tipo: 'erro', texto: 'Erro ao fazer upload do PDF.' });
      }
    });
  }

  public remover(): void {
    this.pdfUrlChange.emit('');
  }
}
