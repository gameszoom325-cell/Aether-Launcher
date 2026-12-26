/**
 * Lightweight, safe recursive-descent arithmetic evaluator for Quick Calc.
 * Zero eval, zero Function constructor, zero network dependency.
 * Port of core/domain QuickCalcEvaluator.kt.
 */
const ALLOWED_CHARS = /^[0-9+\-*/().%\s]+$/;
const HAS_OPERATOR = /[+\-*/%]/;

export function evaluateQuickCalc(expression: string): string | null {
  const cleaned = expression.trim();
  if (cleaned.length < 3 || !ALLOWED_CHARS.test(cleaned) || !HAS_OPERATOR.test(cleaned)) {
    return null;
  }
  try {
    const parser = new CalcParser(cleaned);
    const result = parser.parseExpression();
    if (!parser.isAtEnd()) return null;
    if (!Number.isFinite(result)) return null;
    return formatCalcResult(result);
  } catch {
    return null;
  }
}

function formatCalcResult(value: number): string {
  const rounded = Number(value.toPrecision(10));
  if (Object.is(rounded, -0)) return '0';
  return String(rounded);
}

class CalcParser {
  private pos = 0;

  constructor(private readonly src: string) {}

  isAtEnd(): boolean {
    this.skipWhitespace();
    return this.pos >= this.src.length;
  }

  private skipWhitespace(): void {
    while (this.pos < this.src.length && /\s/.test(this.src[this.pos])) {
      this.pos++;
    }
  }

  private peek(): string | null {
    this.skipWhitespace();
    return this.pos < this.src.length ? this.src[this.pos] : null;
  }

  private consume(): string {
    this.skipWhitespace();
    return this.src[this.pos++];
  }

  parseExpression(): number {
    let left = this.parseTerm();
    while (true) {
      const next = this.peek();
      if (next === '+') {
        this.consume();
        left += this.parseTerm();
      } else if (next === '-') {
        this.consume();
        left -= this.parseTerm();
      } else {
        return left;
      }
    }
  }

  private parseTerm(): number {
    let left = this.parseFactor();
    while (true) {
      const next = this.peek();
      if (next === '*') {
        this.consume();
        left *= this.parseFactor();
      } else if (next === '/') {
        this.consume();
        const right = this.parseFactor();
        if (right === 0) throw new Error('Division by zero');
        left /= right;
      } else if (next === '%') {
        this.consume();
        const right = this.parseFactor();
        if (right === 0) throw new Error('Modulo by zero');
        left %= right;
      } else {
        return left;
      }
    }
  }

  private parseFactor(): number {
    const next = this.peek();
    if (next === '+') {
      this.consume();
      return this.parseFactor();
    }
    if (next === '-') {
      this.consume();
      return -this.parseFactor();
    }
    if (next === '(') {
      this.consume();
      const value = this.parseExpression();
      if (this.consume() !== ')') throw new Error('Missing closing parenthesis');
      return value;
    }
    return this.parseNumber();
  }

  private parseNumber(): number {
    this.skipWhitespace();
    const start = this.pos;
    let seenDot = false;
    while (this.pos < this.src.length) {
      const c = this.src[this.pos];
      if (c >= '0' && c <= '9') {
        this.pos++;
      } else if (c === '.' && !seenDot) {
        seenDot = true;
        this.pos++;
      } else {
        break;
      }
    }
    if (start === this.pos) throw new Error('Expected number');
    return parseFloat(this.src.slice(start, this.pos));
  }
}
