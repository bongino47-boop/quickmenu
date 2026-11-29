package de.quickmenu;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Kleiner Rechenausdruck-Auswerter: + - * / ^ Klammern, Dezimalpunkt oder -komma.
 * Regeln: Punkt vor Strich, ^ bindet am staerksten, -2^2 = -4.
 */
public final class Calc {
	private final String s;
	private int pos = 0;

	private Calc(String s) {
		this.s = s;
	}

	/** Wertet den Ausdruck aus. Wirft eine RuntimeException bei ungueltiger Eingabe. */
	public static double eval(String text) {
		Calc calc = new Calc(text.replace(',', '.').replace(" ", ""));
		double value = calc.expr();
		if (calc.pos != calc.s.length()) {
			throw new IllegalArgumentException("Unerwartetes Zeichen: " + calc.s.charAt(calc.pos));
		}
		if (Double.isNaN(value) || Double.isInfinite(value)) {
			throw new ArithmeticException("Ungueltiges Ergebnis");
		}
		return value;
	}

	/** Zahl huebsch ausgeben: ganze Zahlen ohne Nachkommastellen, sonst bis zu 8 Stellen. */
	public static String format(double v) {
		if (v == Math.rint(v) && Math.abs(v) < 1e15) {
			return Long.toString((long) v);
		}
		BigDecimal rounded = new BigDecimal(v).setScale(8, RoundingMode.HALF_UP);
		if (rounded.signum() == 0) {
			return "0";
		}
		return rounded.stripTrailingZeros().toPlainString();
	}

	private char peek() {
		return pos < s.length() ? s.charAt(pos) : '\0';
	}

	private double expr() {
		double v = term();
		while (true) {
			char c = peek();
			if (c == '+') {
				pos++;
				v += term();
			} else if (c == '-') {
				pos++;
				v -= term();
			} else {
				return v;
			}
		}
	}

	private double term() {
		double v = factor();
		while (true) {
			char c = peek();
			if (c == '*') {
				pos++;
				v *= factor();
			} else if (c == '/') {
				pos++;
				double d = factor();
				if (d == 0) {
					throw new ArithmeticException("Division durch 0");
				}
				v /= d;
			} else {
				return v;
			}
		}
	}

	private double factor() {
		char c = peek();
		if (c == '-') {
			pos++;
			return -factor();
		}
		if (c == '+') {
			pos++;
			return factor();
		}
		return power();
	}

	private double power() {
		double base = atom();
		if (peek() == '^') {
			pos++;
			return Math.pow(base, factor());
		}
		return base;
	}

	private double atom() {
		if (peek() == '(') {
			pos++;
			double v = expr();
			if (peek() != ')') {
				throw new IllegalArgumentException("Klammer fehlt");
			}
			pos++;
			return v;
		}
		int start = pos;
		while (Character.isDigit(peek()) || peek() == '.') {
			pos++;
		}
		if (start == pos) {
			throw new IllegalArgumentException("Zahl erwartet");
		}
		return Double.parseDouble(s.substring(start, pos));
	}
}
