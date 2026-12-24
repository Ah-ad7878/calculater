package pk.org.cas.calculater;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.transition.TransitionManager;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.material.button.MaterialButton;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ConstraintLayout mainLayout;
    private LinearLayout scientificPanel;
    private TextView tvExpression, edScreen;
    private MaterialButton btnScientific, mbDegRad, mbInv;
    private MaterialButton mbSin, mbCos, mbTan, mbLn, mbLog;

    private boolean isScientificOpen = false;
    private boolean isDegreeMode = true;
    private boolean isInvMode = false;
    private boolean isResultDisplayed = false;

    @Override
    protected void attachBaseContext(Context newBase) {
        Configuration config = newBase.getResources().getConfiguration();
        config.fontScale = 1.0f;
        Context context = newBase.createConfigurationContext(config);
        super.attachBaseContext(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            android.view.WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(android.view.WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(
                        android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );
        }

        // 1. Initialize View references
        mainLayout = findViewById(R.id.main);
        scientificPanel = findViewById(R.id.scientific_panel);
        tvExpression = findViewById(R.id.tv_expression);
        edScreen = findViewById(R.id.ed_screen);

        btnScientific = findViewById(R.id.btn_scientific);
        mbDegRad = findViewById(R.id.mb_deg_rad);
        mbInv = findViewById(R.id.mb_inv);

        mbSin = findViewById(R.id.mb_sin);
        mbCos = findViewById(R.id.mb_cos);
        mbTan = findViewById(R.id.mb_tan);
        mbLn = findViewById(R.id.mb_ln);
        mbLog = findViewById(R.id.mb_log);

        // 2. Expandable Scientific Panel Toggle
        if (btnScientific != null) {
            btnScientific.setOnClickListener(v -> {
                if (mainLayout != null) {
                    TransitionManager.beginDelayedTransition(mainLayout);
                }
                isScientificOpen = !isScientificOpen;
                if (scientificPanel != null) {
                    scientificPanel.setVisibility(isScientificOpen ? View.VISIBLE : View.GONE);
                }
                btnScientific.setText(isScientificOpen ? "123" : "√ π e");
            });
        }

        // 3. DEG / RAD Toggle Button
        if (mbDegRad != null) {
            mbDegRad.setOnClickListener(v -> {
                isDegreeMode = !isDegreeMode;
                mbDegRad.setText(isDegreeMode ? "DEG" : "RAD");
                updateLivePreview();
            });
        }

        // 4. 2nd / INV Toggle Button
        if (mbInv != null) {
            mbInv.setOnClickListener(v -> toggleInvMode());
        }

        // 5. Navigation Utilities (Unit Converter & Currency)
        View unitMeasure = findViewById(R.id.unit_measure);
        if (unitMeasure != null) {
            unitMeasure.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, unitCalculate.class)));
        }

        View btnCurrency = findViewById(R.id.btn_currency);
        if (btnCurrency != null) {
            btnCurrency.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CurrencyActivity.class)));
        }

        // 6. Keypad Number Buttons (0-9, dot)
        int[] numberIds = {
                R.id.mb_zero, R.id.mb_one, R.id.mb_two, R.id.mb_three,
                R.id.mb_four, R.id.mb_five, R.id.mb_six, R.id.mb_seven,
                R.id.mb_eight, R.id.mb_nine, R.id.mb_dot
        };
        for (int id : numberIds) {
            View btn = findViewById(id);
            if (btn != null) {
                btn.setOnClickListener(v -> {
                    MaterialButton b = (MaterialButton) v;
                    onNumberOrDotClicked(b.getText().toString());
                });
            }
        }

        // 7. Basic Operator Buttons (+, -, ×, ÷, %, =)
        bindClickListener(R.id.mb_add, v -> onOperatorClicked("+"));
        bindClickListener(R.id.mb_subtract, v -> onOperatorClicked("-"));
        bindClickListener(R.id.mb_multiply, v -> onOperatorClicked("×"));
        bindClickListener(R.id.mb_divide, v -> onOperatorClicked("÷"));
        bindClickListener(R.id.mb_modules, v -> onOperatorClicked("%"));
        bindClickListener(R.id.mb_equal, v -> onEqualClicked());

        // 8. Clear & Delete Buttons
        bindClickListener(R.id.mb_clear, v -> onClearClicked());
        bindClickListener(R.id.mb_del, v -> onDeleteClicked());

        // 9. Scientific & Trigonometric Buttons
        bindClickListener(R.id.mb_sin, v -> onFunctionClicked("sin"));
        bindClickListener(R.id.mb_cos, v -> onFunctionClicked("cos"));
        bindClickListener(R.id.mb_tan, v -> onFunctionClicked("tan"));
        bindClickListener(R.id.mb_ln, v -> onFunctionClicked("ln"));
        bindClickListener(R.id.mb_log, v -> onFunctionClicked("log"));

        bindClickListener(R.id.mb_sqrt, v -> appendExpressionToken("√("));
        bindClickListener(R.id.mb_square, v -> appendExpressionToken("²"));
        bindClickListener(R.id.mb_power, v -> appendExpressionToken("^"));
        bindClickListener(R.id.mb_fact, v -> appendExpressionToken("!"));
        bindClickListener(R.id.mb_inv_x, v -> onInvXClicked());

        bindClickListener(R.id.mb_pi, v -> appendExpressionToken("π"));
        bindClickListener(R.id.mb_e, v -> appendExpressionToken("e"));
        bindClickListener(R.id.mb_lparen, v -> appendExpressionToken("("));
        bindClickListener(R.id.mb_rparen, v -> appendExpressionToken(")"));
    }

    private void bindClickListener(int viewId, View.OnClickListener listener) {
        View v = findViewById(viewId);
        if (v != null) {
            v.setOnClickListener(listener);
        }
    }

    private void toggleInvMode() {
        isInvMode = !isInvMode;
        if (mbInv != null) {
            mbInv.setSelected(isInvMode);
            mbInv.setBackgroundTintList(ColorStateList.valueOf(
                    isInvMode ? Color.parseColor("#4A4A4C") : Color.parseColor("#1C1C1E")));
        }
        if (mbSin != null) mbSin.setText(isInvMode ? "sin⁻¹" : "sin");
        if (mbCos != null) mbCos.setText(isInvMode ? "cos⁻¹" : "cos");
        if (mbTan != null) mbTan.setText(isInvMode ? "tan⁻¹" : "tan");
        if (mbLn != null) mbLn.setText(isInvMode ? "eˣ" : "ln");
        if (mbLog != null) mbLog.setText(isInvMode ? "10ˣ" : "log");
    }

    private void onNumberOrDotClicked(String val) {
        if (isResultDisplayed) {
            if (val.equals(".")) {
                edScreen.setText("0.");
            } else {
                edScreen.setText(val);
            }
            tvExpression.setText("");
            isResultDisplayed = false;
            updateLivePreview();
            return;
        }

        String current = edScreen.getText().toString();
        if (current.equals("0") || current.equals("Error")) {
            if (val.equals(".")) {
                edScreen.setText("0.");
            } else {
                edScreen.setText(val);
            }
        } else {
            if (val.equals(".")) {
                int lastOpIndex = -1;
                for (int i = current.length() - 1; i >= 0; i--) {
                    char c = current.charAt(i);
                    if (c == '+' || c == '-' || c == '×' || c == '÷' || c == '(' || c == ')') {
                        lastOpIndex = i;
                        break;
                    }
                }
                String lastSegment = (lastOpIndex >= 0) ? current.substring(lastOpIndex + 1) : current;
                if (lastSegment.contains(".")) return;
            }
            edScreen.setText(current + val);
        }
        updateLivePreview();
    }

    private void onOperatorClicked(String op) {
        if (isResultDisplayed) {
            isResultDisplayed = false;
        }
        String current = edScreen.getText().toString();
        if (current.equals("Error")) {
            current = "0";
        }
        if (current.isEmpty()) {
            current = "0";
        }
        char lastChar = current.charAt(current.length() - 1);
        if (lastChar == '+' || lastChar == '-' || lastChar == '×' || lastChar == '÷') {
            current = current.substring(0, current.length() - 1);
        }
        edScreen.setText(current + op);
        updateLivePreview();
    }

    private void onFunctionClicked(String func) {
        if (func.equals("sin")) {
            appendExpressionToken(isInvMode ? "sin⁻¹(" : "sin(");
        } else if (func.equals("cos")) {
            appendExpressionToken(isInvMode ? "cos⁻¹(" : "cos(");
        } else if (func.equals("tan")) {
            appendExpressionToken(isInvMode ? "tan⁻¹(" : "tan(");
        } else if (func.equals("ln")) {
            appendExpressionToken(isInvMode ? "e^(" : "ln(");
        } else if (func.equals("log")) {
            appendExpressionToken(isInvMode ? "10^(" : "log(");
        }
    }

    private void appendExpressionToken(String token) {
        if (isResultDisplayed) {
            if (token.equals("+") || token.equals("-") || token.equals("×") || token.equals("÷") || token.equals("^") || token.equals("²") || token.equals("!")) {
                isResultDisplayed = false;
            } else {
                edScreen.setText(token);
                tvExpression.setText("");
                isResultDisplayed = false;
                updateLivePreview();
                return;
            }
        }
        String current = edScreen.getText().toString();
        if (current.equals("0") || current.equals("Error")) {
            if (token.equals("²") || token.equals("!") || token.equals("^")) {
                edScreen.setText("0" + token);
            } else {
                edScreen.setText(token);
            }
        } else {
            edScreen.setText(current + token);
        }
        updateLivePreview();
    }

    private void onInvXClicked() {
        String current = edScreen.getText().toString();
        if (isResultDisplayed || (!current.equals("0") && !current.equals("Error") && !current.isEmpty())) {
            edScreen.setText("1/(" + current + ")");
            isResultDisplayed = false;
        } else {
            appendExpressionToken("1/(");
        }
        updateLivePreview();
    }

    private void onDeleteClicked() {
        if (isResultDisplayed) {
            edScreen.setText("0");
            tvExpression.setText("");
            isResultDisplayed = false;
            return;
        }
        String current = edScreen.getText().toString();
        if (current.equals("Error") || current.length() <= 1) {
            edScreen.setText("0");
            tvExpression.setText("");
            return;
        }

        String[] funcs = {"sin⁻¹(", "cos⁻¹(", "tan⁻¹(", "sin(", "cos(", "tan(", "log(", "ln(", "10^(", "e^(", "1/(", "√("};
        for (String f : funcs) {
            if (current.endsWith(f)) {
                current = current.substring(0, current.length() - f.length());
                edScreen.setText(current.isEmpty() ? "0" : current);
                updateLivePreview();
                return;
            }
        }

        current = current.substring(0, current.length() - 1);
        edScreen.setText(current.isEmpty() ? "0" : current);
        updateLivePreview();
    }

    private void onClearClicked() {
        edScreen.setText("0");
        tvExpression.setText("");
        isResultDisplayed = false;
    }

    private void updateLivePreview() {
        if (isResultDisplayed) return;
        String expr = edScreen.getText().toString().trim();
        if (expr.isEmpty() || expr.equals("Error")) {
            tvExpression.setText("");
            return;
        }

        boolean hasOpOrFunc = false;
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '+' || c == '-' || c == '×' || c == '÷' || c == '^' || c == '²' || c == '!' || c == '%' || c == '(' || c == '√' || c == 'π' || c == 'e') {
                hasOpOrFunc = true;
                break;
            }
        }
        if (!hasOpOrFunc) {
            tvExpression.setText("");
            return;
        }

        try {
            ExpressionParser parser = new ExpressionParser(expr, isDegreeMode);
            double result = parser.parse();
            String formatted = formatResult(result);
            if (!formatted.equals("Error")) {
                tvExpression.setText("= " + formatted);
            }
        } catch (Exception ignored) {
            // Expression is mid-typing (e.g. "2+"), keep current live preview or empty
        }
    }

    private void onEqualClicked() {
        String expression = edScreen.getText().toString().trim();
        if (expression.isEmpty() || expression.equals("Error")) return;

        try {
            ExpressionParser parser = new ExpressionParser(expression, isDegreeMode);
            double result = parser.parse();

            String formattedResult = formatResult(result);
            tvExpression.setText(expression + " =");
            edScreen.setText(formattedResult);
            isResultDisplayed = true;
        } catch (Exception e) {
            tvExpression.setText(expression + " =");
            edScreen.setText("Error");
            isResultDisplayed = true;
        }
    }

    private String formatResult(double val) {
        if (Double.isNaN(val) || Double.isInfinite(val)) {
            return "Error";
        }
        if (Math.abs(val) < 1e-10) {
            val = 0.0;
        }

        long longVal = Math.round(val);
        if (Math.abs(val - longVal) < 1e-11) {
            return String.valueOf(longVal);
        }

        DecimalFormat df = new DecimalFormat("0.##########", new DecimalFormatSymbols(Locale.US));
        return df.format(val);
    }

    public static class ExpressionParser {
        private final String str;
        private int pos = -1;
        private int ch;
        private final boolean isDegreeMode;

        public ExpressionParser(String str, boolean isDegreeMode) {
            this.str = preprocess(str);
            this.isDegreeMode = isDegreeMode;
        }

        private String preprocess(String s) {
            if (s == null) return "";
            s = s.replace("×", "*")
                 .replace("÷", "/")
                 .replace("π", "pi")
                 .replace("√", "sqrt")
                 .replace("sin⁻¹", "asin")
                 .replace("cos⁻¹", "acos")
                 .replace("tan⁻¹", "atan")
                 .replace("²", "^2");

            StringBuilder sb = new StringBuilder();
            int len = s.length();
            for (int i = 0; i < len; i++) {
                char c = s.charAt(i);
                sb.append(c);
                if (i < len - 1) {
                    char next = s.charAt(i + 1);
                    boolean currentIsEnd = (Character.isDigit(c) || c == ')' || c == 'π' || c == '%' || c == '!' || c == 'e');
                    if (c == 'i' && i > 0 && s.charAt(i - 1) == 'p') {
                        currentIsEnd = true;
                    }

                    boolean nextIsStart = (Character.isLetter(next) || next == '(' || next == 'π' || next == '√');
                    boolean currentIsGroupEnd = (c == ')' || c == '%' || c == '!' || c == 'e' || (c == 'i' && i > 0 && s.charAt(i - 1) == 'p'));
                    boolean nextIsDigit = Character.isDigit(next);

                    if ((currentIsEnd && nextIsStart) || (currentIsGroupEnd && nextIsDigit)) {
                        sb.append('*');
                    }
                }
            }
            return sb.toString();
        }

        private void nextChar() {
            ch = (++pos < str.length()) ? str.charAt(pos) : -1;
        }

        private boolean eat(int charToEat) {
            while (ch == ' ') nextChar();
            if (ch == charToEat) {
                nextChar();
                return true;
            }
            return false;
        }

        public double parse() {
            nextChar();
            double x = parseExpression();
            if (pos < str.length()) {
                throw new RuntimeException("Unexpected character: " + (char) ch);
            }
            if (Double.isNaN(x) || Double.isInfinite(x)) {
                throw new ArithmeticException("Invalid result");
            }
            if (Math.abs(x) < 1e-10) {
                x = 0.0;
            }
            return x;
        }

        private double parseExpression() {
            double x = parseTerm();
            for (;;) {
                if (eat('+')) x += parseTerm();
                else if (eat('-')) x -= parseTerm();
                else return x;
            }
        }

        private double parseTerm() {
            double x = parseFactor();
            for (;;) {
                if (eat('*')) {
                    x *= parseFactor();
                } else if (eat('/')) {
                    double divisor = parseFactor();
                    if (Math.abs(divisor) < 1e-15) {
                        throw new ArithmeticException("Division by zero");
                    }
                    x /= divisor;
                } else if (eat('%')) {
                    double divisor = parseFactor();
                    if (Math.abs(divisor) < 1e-15) {
                        throw new ArithmeticException("Modulo by zero");
                    }
                    x %= divisor;
                } else {
                    return x;
                }
            }
        }

        private double parseFactor() {
            double x = parseUnary();
            if (eat('^')) {
                double exponent = parseFactor();
                if (x < 0 && Math.floor(exponent) != exponent) {
                    throw new ArithmeticException("Negative base with non-integer exponent");
                }
                if (x == 0 && exponent < 0) {
                    throw new ArithmeticException("Zero raised to negative power");
                }
                x = Math.pow(x, exponent);
            }
            return x;
        }

        private double parseUnary() {
            if (eat('+')) return parseUnary();
            if (eat('-')) return -parseUnary();
            return parsePostfix();
        }

        private double parsePostfix() {
            double x = parsePrimary();
            for (;;) {
                if (eat('!')) {
                    if (x < 0 || Math.abs(x - Math.round(x)) > 1e-9 || x > 170) {
                        throw new ArithmeticException("Invalid factorial operand");
                    }
                    x = factorial((int) Math.round(x));
                } else if (eat('%')) {
                    x = x / 100.0;
                } else {
                    return x;
                }
            }
        }

        private double parsePrimary() {
            int startPos = this.pos;
            if (eat('(')) {
                double x = parseExpression();
                eat(')'); // Auto-close parenthesis if omitted
                return x;
            }

            if ((ch >= '0' && ch <= '9') || ch == '.') {
                while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                return Double.parseDouble(str.substring(startPos, this.pos));
            }

            if (ch >= 'a' && ch <= 'z') {
                while ((ch >= 'a' && ch <= 'z') || Character.isDigit(ch)) nextChar();
                String func = str.substring(startPos, this.pos);

                if (func.equals("pi")) return Math.PI;
                if (func.equals("e")) return Math.E;

                double arg;
                if (eat('(')) {
                    arg = parseExpression();
                    eat(')');
                } else {
                    arg = parseUnary();
                }

                return evalFunction(func, arg);
            }

            throw new RuntimeException("Unexpected character: " + (char) ch);
        }

        private double evalFunction(String func, double arg) {
            switch (func) {
                case "sin": {
                    if (isDegreeMode) {
                        double normDeg = Math.abs(arg) % 360;
                        if (Math.abs(normDeg) < 1e-7 || Math.abs(normDeg - 180) < 1e-7 || Math.abs(normDeg - 360) < 1e-7) {
                            return 0.0;
                        }
                        double rad = Math.toRadians(arg);
                        double res = Math.sin(rad);
                        return Math.abs(res) < 1e-10 ? 0.0 : res;
                    } else {
                        double res = Math.sin(arg);
                        return Math.abs(res) < 1e-10 ? 0.0 : res;
                    }
                }
                case "cos": {
                    if (isDegreeMode) {
                        double normDeg = Math.abs(arg) % 360;
                        if (Math.abs(normDeg - 90) < 1e-7 || Math.abs(normDeg - 270) < 1e-7) {
                            return 0.0;
                        }
                        double rad = Math.toRadians(arg);
                        double res = Math.cos(rad);
                        return Math.abs(res) < 1e-10 ? 0.0 : res;
                    } else {
                        double res = Math.cos(arg);
                        return Math.abs(res) < 1e-10 ? 0.0 : res;
                    }
                }
                case "tan": {
                    if (isDegreeMode) {
                        double normDeg = Math.abs(arg) % 180;
                        if (Math.abs(normDeg - 90) < 1e-7) {
                            throw new ArithmeticException("tan(90°) is undefined");
                        }
                        if (Math.abs(normDeg) < 1e-7 || Math.abs(normDeg - 180) < 1e-7) {
                            return 0.0;
                        }
                        double rad = Math.toRadians(arg);
                        double res = Math.tan(rad);
                        return Math.abs(res) < 1e-10 ? 0.0 : res;
                    } else {
                        if (Math.abs(Math.cos(arg)) < 1e-14) {
                            throw new ArithmeticException("tan is undefined");
                        }
                        double res = Math.tan(arg);
                        return Math.abs(res) < 1e-10 ? 0.0 : res;
                    }
                }
                case "asin": {
                    if (arg < -1.0 || arg > 1.0) {
                        throw new ArithmeticException("asin out of domain [-1, 1]");
                    }
                    double rad = Math.asin(arg);
                    return isDegreeMode ? Math.toDegrees(rad) : rad;
                }
                case "acos": {
                    if (arg < -1.0 || arg > 1.0) {
                        throw new ArithmeticException("acos out of domain [-1, 1]");
                    }
                    double rad = Math.acos(arg);
                    return isDegreeMode ? Math.toDegrees(rad) : rad;
                }
                case "atan": {
                    double rad = Math.atan(arg);
                    return isDegreeMode ? Math.toDegrees(rad) : rad;
                }
                case "log": {
                    if (arg <= 0) {
                        throw new ArithmeticException("log of non-positive number");
                    }
                    return Math.log10(arg);
                }
                case "ln": {
                    if (arg <= 0) {
                        throw new ArithmeticException("ln of non-positive number");
                    }
                    return Math.log(arg);
                }
                case "sqrt": {
                    if (arg < 0) {
                        throw new ArithmeticException("sqrt of negative number");
                    }
                    return Math.sqrt(arg);
                }
                default:
                    throw new RuntimeException("Unknown function: " + func);
            }
        }

        private double factorial(int n) {
            if (n < 0) throw new ArithmeticException("Factorial of negative number");
            double fact = 1;
            for (int i = 2; i <= n; i++) {
                fact *= i;
            }
            return fact;
        }
    }
}
