package com.astra.scientific;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(10, 16, 31);
    private final int PANEL = Color.rgb(20, 30, 51);
    private final int BLUE = Color.rgb(40, 130, 255);
    private final int CYAN = Color.rgb(0, 210, 220);
    private final int WHITE = Color.rgb(238, 244, 255);
    private final int MUTED = Color.rgb(145, 165, 195);

    private EditText expression;
    private TextView result;
    private TextView modeLabel;
    private boolean degrees = true;
    private String lastAnswer = "0";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
        );

        createInterface();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private TextView text(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private void createInterface() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(18), dp(12), dp(18), dp(12));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, dp(8), 0, dp(18));

        TextView logo = text("✦", 34, CYAN);
        logo.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(logo);

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(10), 0, 0, 0);

        TextView title = text("ASTRA", 25, WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);

        TextView subtitle = text("SCIENTIFIC  •  v1.0", 10, CYAN);
        subtitle.setLetterSpacing(0.15f);

        brand.addView(title);
        brand.addView(subtitle);
        header.addView(brand);

        content.addView(header);

        LinearLayout display = new LinearLayout(this);
        display.setOrientation(LinearLayout.VERTICAL);
        display.setPadding(dp(18), dp(18), dp(18), dp(18));
        display.setBackground(shape(PANEL, 22));

        TextView displayTitle = text("MATHEMATICAL ENGINE", 10, MUTED);
        displayTitle.setLetterSpacing(0.12f);
        display.addView(displayTitle);

        expression = new EditText(this);
        expression.setSingleLine(true);
        expression.setTextSize(25);
        expression.setTextColor(WHITE);
        expression.setHintTextColor(MUTED);
        expression.setHint("Enter expression...");
        expression.setBackgroundColor(Color.TRANSPARENT);
        expression.setPadding(0, dp(20), 0, dp(10));
        expression.setInputType(
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        );
        display.addView(expression);

        result = text("0", 34, CYAN);
        result.setGravity(Gravity.END);
        result.setTypeface(Typeface.DEFAULT_BOLD);
        result.setPadding(0, dp(8), 0, dp(5));
        display.addView(result);

        content.addView(display);

        LinearLayout modeRow = new LinearLayout(this);
        modeRow.setGravity(Gravity.CENTER_VERTICAL);
        modeRow.setPadding(0, dp(14), 0, dp(12));

        modeLabel = text("ANGLE: DEG", 12, CYAN);
        modeLabel.setTypeface(Typeface.DEFAULT_BOLD);
        modeRow.addView(modeLabel);

        View spacer = new View(this);
        modeRow.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1));

        Button modeButton = makeButton("DEG / RAD", BLUE);
        modeButton.setOnClickListener(v -> {
            degrees = !degrees;
            modeLabel.setText(degrees ? "ANGLE: DEG" : "ANGLE: RAD");
        });
        modeRow.addView(modeButton);

        content.addView(modeRow);

        addRow(content, "sin", "cos", "tan", "√");
        addRow(content, "asin", "acos", "atan", "x²");
        addRow(content, "log", "ln", "(", ")");
        addRow(content, "7", "8", "9", "÷");
        addRow(content, "4", "5", "6", "×");
        addRow(content, "1", "2", "3", "−");
        addRow(content, "0", ".", "π", "+");
        addRow(content, "e", "^", "DEL", "C");

        Button equals = makeButton("CALCULATE  =", BLUE);
        equals.setTextSize(19);
        LinearLayout.LayoutParams equalsParams =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(60)
            );
        equalsParams.setMargins(0, dp(8), 0, dp(12));
        equals.setLayoutParams(equalsParams);
        equals.setOnClickListener(v -> calculate());
        content.addView(equals);

        TextView footer = text(
            "ASTRA SCIENTIFIC  •  MATHEMATICS & PHYSICS",
            10, MUTED
        );
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(12), 0, dp(8));
        content.addView(footer);

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1
        ));

        setContentView(root);
    }

    private void addRow(LinearLayout parent, String... labels) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        for (String label : labels) {
            int color = PANEL;

            if (label.equals("=")) color = BLUE;
            if (label.equals("C") || label.equals("DEL")) {
                color = Color.rgb(90, 43, 65);
            }
            if (label.equals("+") || label.equals("−") ||
                label.equals("×") || label.equals("÷") ||
                label.equals("^")) {
                color = Color.rgb(30, 65, 105);
            }

            Button button = makeButton(label, color);
            LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(0, dp(57), 1);
            params.setMargins(dp(3), dp(3), dp(3), dp(3));
            button.setLayoutParams(params);

            button.setOnClickListener(v -> press(label));
            row.addView(button);
        }

        parent.addView(row);
    }

    private Button makeButton(String label, int color) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(WHITE);
        button.setTextSize(15);
        button.setAllCaps(false);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setBackground(shape(color, 15));
        button.setPadding(dp(3), 0, dp(3), 0);
        return button;
    }

    private void press(String key) {
        int start = Math.max(expression.getSelectionStart(), 0);
        int end = Math.max(expression.getSelectionEnd(), 0);

        if (key.equals("C")) {
            expression.setText("");
            result.setText("0");
            return;
        }

        if (key.equals("DEL")) {
            if (start == end && start > 0) start--;
            if (start != end) {
                expression.getText().delete(start, end);
            }
            return;
        }

        String value = key;

        switch (key) {
            case "×": value = "*"; break;
            case "÷": value = "/"; break;
            case "−": value = "-"; break;
            case "π": value = "pi"; break;
            case "√": value = "sqrt("; break;
            case "sin":
            case "cos":
            case "tan":
            case "asin":
            case "acos":
            case "atan":
            case "log":
            case "ln":
                value = key + "(";
                break;
            case "x²": value = "^2"; break;
        }

        expression.getText().replace(start, end, value);
        expression.setSelection(start + value.length());
    }

    private void calculate() {
        String input = expression.getText().toString().trim();

        if (input.isEmpty()) return;

        try {
            double answer = new MathParser(input, degrees).parse();

            if (Double.isNaN(answer) || Double.isInfinite(answer)) {
                throw new RuntimeException("Result is not finite");
            }

            lastAnswer = format(answer);
            result.setText(lastAnswer);
        } catch (Exception e) {
            result.setText("Invalid expression");
            Toast.makeText(
                this,
                "Please check your expression.",
                Toast.LENGTH_SHORT
            ).show();
        }
    }

    private String format(double value) {
        if (Math.abs(value) < 1e-12) value = 0;
        return String.format(Locale.US, "%.10g", value);
    }

    private static class MathParser {
        private final String input;
        private final boolean degrees;
        private int pos = 0;

        MathParser(String input, boolean degrees) {
            this.input = input;
            this.degrees = degrees;
        }

        double parse() {
            double value = expression();
            skipSpaces();

            if (pos < input.length()) {
                throw new RuntimeException("Unexpected character");
            }

            return value;
        }

        private void skipSpaces() {
            while (pos < input.length() &&
                Character.isWhitespace(input.charAt(pos))) {
                pos++;
            }
        }

        private boolean eat(char c) {
            skipSpaces();
            if (pos < input.length() && input.charAt(pos) == c) {
                pos++;
                return true;
            }
            return false;
        }

        private double expression() {
            double value = term();

            while (true) {
                if (eat('+')) {
                    value += term();
                } else if (eat('-')) {
                    value -= term();
                } else {
                    return value;
                }
            }
        }

        private double term() {
            double value = power();

            while (true) {
                if (eat('*')) {
                    value *= power();
                } else if (eat('/')) {
                    value /= power();
                } else {
                    return value;
                }
            }
        }

        private double power() {
            double value = unary();
            if (eat('^')) {
                value = Math.pow(value, power());
            }
            return value;
        }

        private double unary() {
            if (eat('+')) return unary();
            if (eat('-')) return -unary();
            return primary();
        }

        private double primary() {
            skipSpaces();

            if (eat('(')) {
                double value = expression();
                if (!eat(')')) {
                    throw new RuntimeException("Missing closing bracket");
                }
                return value;
            }

            if (pos < input.length() &&
                (Character.isDigit(input.charAt(pos)) ||
                 input.charAt(pos) == '.')) {
                return number();
            }

            if (pos < input.length() &&
                Character.isLetter(input.charAt(pos))) {
                String name = identifier().toLowerCase(Locale.US);

                if (name.equals("pi")) return Math.PI;
                if (name.equals("e")) return Math.E;

                if (!eat('(')) {
                    throw new RuntimeException("Function needs parentheses");
                }

                double x = expression();

                if (!eat(')')) {
                    throw new RuntimeException("Missing closing bracket");
                }

                return function(name, x);
            }

            throw new RuntimeException("Unexpected input");
        }

        private String identifier() {
            int start = pos;
            while (pos < input.length() &&
                Character.isLetter(input.charAt(pos))) {
                pos++;
            }
            return input.substring(start, pos);
        }

        private double number() {
            int start = pos;

            while (pos < input.length() &&
                (Character.isDigit(input.charAt(pos)) ||
                 input.charAt(pos) == '.')) {
                pos++;
            }

            if (pos < input.length() &&
                (input.charAt(pos) == 'e' ||
                 input.charAt(pos) == 'E')) {
                pos++;
                if (pos < input.length() &&
                    (input.charAt(pos) == '+' ||
                     input.charAt(pos) == '-')) {
                    pos++;
                }
                while (pos < input.length() &&
                    Character.isDigit(input.charAt(pos))) {
                    pos++;
                }
            }

            return Double.parseDouble(input.substring(start, pos));
        }

        private double angle(double x) {
            return degrees ? Math.toRadians(x) : x;
        }

        private double function(String name, double x) {
            switch (name) {
                case "sin": return Math.sin(angle(x));
                case "cos": return Math.cos(angle(x));
                case "tan": return Math.tan(angle(x));
                case "asin":
                    return degrees ? Math.toDegrees(Math.asin(x)) : Math.asin(x);
                case "acos":
                    return degrees ? Math.toDegrees(Math.acos(x)) : Math.acos(x);
                case "atan":
                    return degrees ? Math.toDegrees(Math.atan(x)) : Math.atan(x);
                case "sqrt": return Math.sqrt(x);
                case "log": return Math.log10(x);
                case "ln": return Math.log(x);
                case "abs": return Math.abs(x);
                case "exp": return Math.exp(x);
                default: throw new RuntimeException("Unknown function");
            }
        }
    }
}