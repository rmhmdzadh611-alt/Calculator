package com.example.calc;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.math.BigDecimal;
import java.math.MathContext;

public class MainActivity extends Activity {
    private String s = "";
    private String p = "";
    private int i;
    private TextView screen;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        screen = new TextView(this);
        screen.setTextSize(40);
        screen.setGravity(Gravity.BOTTOM | Gravity.RIGHT);
        screen.setPadding(32, 32, 32, 32);
        root.addView(screen, new LinearLayout.LayoutParams(-1, 0, 2));
        String[][] rows = {{"√", "^"}, {"C", "⌫", "%", "÷"}, {"7", "8", "9", "×"},
                {"4", "5", "6", "−"}, {"1", "2", "3", "+"}, {"0", ".", "="}};
        for (String[] r : rows) {
            LinearLayout line = new LinearLayout(this);
            for (String key : r) {
                Button b = new Button(this);
                b.setText(key);
                b.setTextSize(24);
                b.setOnClickListener(v -> press(key));
                line.addView(b, new LinearLayout.LayoutParams(0, -1, key.equals("0") ? 2 : 1));
            }
            root.addView(line, new LinearLayout.LayoutParams(-1, 0, 1));
        }
        setContentView(root);
        if (state != null) s = state.getString("s", "");
        screen.setText(s.isEmpty() ? "0" : s);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("s", s);
    }

    private void press(String c) {
        char last = s.isEmpty() ? ' ' : s.charAt(s.length() - 1);
        boolean digit = Character.isDigit(last) || last == '.';
        if (c.equals("C")) s = "";
        else if (c.equals("⌫")) { if (!s.isEmpty()) s = s.substring(0, s.length() - 1); }
        else if (c.equals("=")) {
            String t = s.replaceAll("[÷×−+^√]+$", "");
            if (t.isEmpty()) return;
            double v = calc(t);
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                s = "";
                screen.setText("محاسبه ممکن نیست");
                return;
            }
            s = new BigDecimal(v).round(new MathContext(12)).stripTrailingZeros()
                    .toPlainString().replace('-', '−');
        }
        else if (c.equals("√")) s += (digit || last == '%') ? "×√" : "√";
        else if ("÷×−+^".contains(c)) {
            if (s.isEmpty()) { if (c.equals("−")) s = c; }
            else if (last == '√') return;
            else if (c.equals("−") && last == '^') s += c;
            else if ("÷×−+^".indexOf(last) >= 0) {
                String b = s.replaceAll("[÷×−+^]+$", "");
                if (!b.isEmpty() && !b.endsWith("√")) s = b + c;
            } else s += c;
        }
        else if (c.equals("%")) { if (digit) s += c; }
        else if (c.equals(".")) {
            if (!s.matches(".*\\.\\d*%?$") && last != '%') s += Character.isDigit(last) ? "." : "0.";
        }
        else if (last != '%') s += c;
        screen.setText(s.isEmpty() ? "0" : s);
    }

    private double calc(String text) { p = text; i = 0; return sum(); }

    private boolean eat(char c) {
        if (i < p.length() && p.charAt(i) == c) { i++; return true; }
        return false;
    }

    private double sum() {
        double v = term();
        while (true) {
            if (eat('+')) v += term();
            else if (eat('−')) v -= term();
            else return v;
        }
    }

    private double term() {
        double v = unary();
        while (true) {
            if (eat('×')) v *= unary();
            else if (eat('÷')) v /= unary();
            else return v;
        }
    }

    private double unary() {
        if (eat('−')) return -unary();
        double b = root();
        return eat('^') ? Math.pow(b, unary()) : b;
    }

    private double root() {
        if (eat('√')) return Math.sqrt(root());
        int start = i;
        while (i < p.length() && (Character.isDigit(p.charAt(i)) || p.charAt(i) == '.')) i++;
        if (start == i) return Double.NaN;
        double n = Double.parseDouble(p.substring(start, i));
        return eat('%') ? n / 100 : n;
    }
}
