package dev.serega;

/** Разбор выражений: + - * / ^ % и скобки. */
public class Calc {
    private final String s;
    private int i;

    private Calc(String s) { this.s = s.replace(" ", "").replace(',', '.'); }

    public static String solve(String text) {
        try {
            Calc c = new Calc(text);
            double v = c.sum();
            if (c.i < c.s.length() || Double.isNaN(v) || Double.isInfinite(v)) return "Ошибка";
            if (v == Math.rint(v) && Math.abs(v) < 1e15) return String.valueOf((long) v);
            return String.valueOf(Math.round(v * 1e8) / 1e8);
        } catch (RuntimeException e) {
            return "Ошибка";
        }
    }

    private boolean eat(char c) {
        if (i < s.length() && s.charAt(i) == c) { i++; return true; }
        return false;
    }

    private double sum() {
        double v = product();
        while (true) {
            if (eat('+')) v += product();
            else if (eat('-')) v -= product();
            else return v;
        }
    }

    private double product() {
        double v = unary();
        while (true) {
            if (eat('*')) v *= unary();
            else if (eat('/')) v /= unary();
            else return v;
        }
    }

    private double unary() {
        if (eat('-')) return -unary();
        double v = atom();
        if (eat('^')) v = Math.pow(v, unary());
        return v;
    }

    private double atom() {
        double v;
        if (eat('(')) {
            v = sum();
            if (!eat(')')) throw new IllegalStateException();
        } else {
            int start = i;
            while (i < s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.')) i++;
            v = Double.parseDouble(s.substring(start, i));
        }
        while (eat('%')) v /= 100;
        return v;
    }
}
