import Prism from 'prismjs';
import 'prismjs/components/prism-clike';
import 'prismjs/components/prism-c';
import 'prismjs/components/prism-cpp';
import 'prismjs/components/prism-csharp';
import 'prismjs/components/prism-java';
import 'prismjs/components/prism-python';
import 'prismjs/components/prism-javascript';
import 'prismjs/components/prism-typescript';
import 'prismjs/components/prism-sql';
import 'prismjs/components/prism-rust';
import 'prismjs/components/prism-go';
import { escapeHtml } from './html.util';

export interface LinguagemSuportada {
  valor: string;
  rotulo: string;
}

export const LINGUAGENS_SUPORTADAS: readonly LinguagemSuportada[] = [
  { valor: 'java', rotulo: 'Java' },
  { valor: 'python', rotulo: 'Python' },
  { valor: 'cpp', rotulo: 'C++' },
  { valor: 'c', rotulo: 'C' },
  { valor: 'csharp', rotulo: 'C#' },
  { valor: 'javascript', rotulo: 'JavaScript' },
  { valor: 'typescript', rotulo: 'TypeScript' },
  { valor: 'sql', rotulo: 'SQL' },
  { valor: 'rust', rotulo: 'Rust' },
  { valor: 'go', rotulo: 'Go' }
];

const ALIAS_PRISM: Record<string, string> = {
  js: 'javascript',
  ts: 'typescript',
  py: 'python',
  'c++': 'cpp',
  'c#': 'csharp',
  cs: 'csharp',
  golang: 'go',
  rs: 'rust'
};

export function normalizarLinguagemPrism(linguagem?: string | null): string {
  const raw = (linguagem || '').trim().toLowerCase();
  if (!raw) return 'clike';
  return ALIAS_PRISM[raw] || raw;
}

export function destacarCodigoPrism(codigo: string, linguagem?: string | null): string {
  if (!codigo) return '';
  const lang = normalizarLinguagemPrism(linguagem);
  const grammar = Prism.languages[lang] || Prism.languages['clike'];

  try {
    if (grammar) {
      return Prism.highlight(codigo, grammar, lang);
    }
  } catch {
    // Fallback seguro caso Prism falhe em algum token inesperado
  }

  return escapeHtml(codigo);
}
