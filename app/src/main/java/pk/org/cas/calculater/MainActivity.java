package pk.org.cas.calculater;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    TextView ed_screen, tv_expression;
    MaterialButton mb_clear, mb_del, mb_modules, mb_divide, mb_multiply, mb_subtract, mb_add, mb_equal, mb_one, mb_two, mb_three, mb_four, mb_five, mb_six, mb_seven, mb_eight, mb_nine, mb_zero, mb_dot, unit_measure,btn_currency;

    private boolean isResultShown = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ed_screen = findViewById(R.id.ed_screen);
        tv_expression = findViewById(R.id.tv_expression);

        mb_add = findViewById(R.id.mb_add);
        mb_divide = findViewById(R.id.mb_divide);
        mb_multiply = findViewById(R.id.mb_multiply);
        mb_subtract = findViewById(R.id.mb_subtract);
        mb_modules = findViewById(R.id.mb_modules);
        mb_clear = findViewById(R.id.mb_clear);
        mb_del = findViewById(R.id.mb_del);
        mb_equal = findViewById(R.id.mb_equal);
        mb_dot = findViewById(R.id.mb_dot);
        mb_one = findViewById(R.id.mb_one);
        mb_two = findViewById(R.id.mb_two);
        mb_three = findViewById(R.id.mb_three);
        mb_four = findViewById(R.id.mb_four);
        mb_five = findViewById(R.id.mb_five);
        mb_six = findViewById(R.id.mb_six);
        mb_seven = findViewById(R.id.mb_seven);
        mb_eight = findViewById(R.id.mb_eight);
        mb_nine = findViewById(R.id.mb_nine);
        mb_zero = findViewById(R.id.mb_zero);
        unit_measure = findViewById(R.id.unit_measure);
        btn_currency = findViewById(R.id.btn_currency);

        if (savedInstanceState != null) {
            tv_expression.setText(savedInstanceState.getString("saved_expression", ""));
            ed_screen.setText(savedInstanceState.getString("saved_screen", ""));
            isResultShown = savedInstanceState.getBoolean("is_result_shown", false);
        }

        unit_measure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, unitCalculate.class);
                startActivity(intent);
            }
        });

        btn_currency.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, CurrencyActivity.class));
            }
        });

        View.OnClickListener appendListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MaterialButton button = (MaterialButton) v;
                String buttonText = button.getText().toString();
                String currentText = ed_screen.getText().toString();

                if (currentText.equals("Error")) {
                    currentText = "";
                    ed_screen.setText("");
                    tv_expression.setText("");
                }

                boolean isNewOp = Calculator.isOperator(buttonText.charAt(0));

                if (isResultShown) {
                    tv_expression.setText("");
                    if (!isNewOp) {
                        currentText = "";
                        ed_screen.setText("");
                    }
                    isResultShown = false;
                }

                if (currentText.length() >= 50) {
                    Toast.makeText(MainActivity.this, "Character limit reached", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (currentText.isEmpty()) {
                    if (isNewOp) {
                        if (buttonText.equals("-")) {
                            appendScreen(buttonText);
                        } else {
                            Toast.makeText(MainActivity.this, "Cannot start with an operator", Toast.LENGTH_SHORT).show();
                        }
                        return;
                    }
                    if (buttonText.equals(".")) {
                        appendScreen("0.");
                        return;
                    }
                    appendScreen(buttonText);
                    return;
                }

                char lastChar = currentText.charAt(currentText.length() - 1);

                if (isNewOp) {
                    if (Calculator.isOperator(lastChar)) {
                        if (currentText.length() == 1 && lastChar == '-') {
                            return;
                        }
                        setScreen(currentText.substring(0, currentText.length() - 1) + buttonText);
                    } else {
                        appendScreen(buttonText);
                    }
                    return;
                }

                if (buttonText.equals(".")) {
                    if (Calculator.isOperator(lastChar)) {
                        appendScreen("0.");
                        return;
                    }
                    String[] tokens = currentText.split("[+\\-*/%]");
                    if (tokens.length > 0) {
                        String currentNum = tokens[tokens.length - 1];
                        if (currentNum.contains(".")) {
                            return;
                        }
                    }
                }

                appendScreen(buttonText);
            }
        };

        mb_one.setOnClickListener(appendListener);
        mb_two.setOnClickListener(appendListener);
        mb_three.setOnClickListener(appendListener);
        mb_four.setOnClickListener(appendListener);
        mb_five.setOnClickListener(appendListener);
        mb_six.setOnClickListener(appendListener);
        mb_seven.setOnClickListener(appendListener);
        mb_eight.setOnClickListener(appendListener);
        mb_nine.setOnClickListener(appendListener);
        mb_zero.setOnClickListener(appendListener);
        mb_dot.setOnClickListener(appendListener);
        mb_add.setOnClickListener(appendListener);
        mb_subtract.setOnClickListener(appendListener);
        mb_multiply.setOnClickListener(appendListener);
        mb_divide.setOnClickListener(appendListener);
        mb_modules.setOnClickListener(appendListener);

        mb_equal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String expression = ed_screen.getText().toString();
                if (!expression.isEmpty() && !expression.equals("Error")) {
                    if (Calculator.isOperator(expression.charAt(expression.length() - 1))) {
                        expression = expression.substring(0, expression.length() - 1);
                    }
                    if (!expression.isEmpty()) {
                        calculateResult(expression);
                    }
                }
            }
        });

        mb_clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setScreen("");
                tv_expression.setText("");
                isResultShown = false;
            }
        });

        mb_del.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = ed_screen.getText().toString();
                if (text.equals("Error")) {
                    setScreen("");
                    tv_expression.setText("");
                    isResultShown = false;
                    return;
                }
                if (!text.isEmpty()) {
                    setScreen(text.substring(0, text.length() - 1));
                    if (isResultShown) {
                        tv_expression.setText("");
                        isResultShown = false;
                    }
                }
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("saved_expression", tv_expression.getText().toString());
        outState.putString("saved_screen", ed_screen.getText().toString());
        outState.putBoolean("is_result_shown", isResultShown);
    }

    private void animateScreenSubtle() {
        if (ed_screen != null) {
            ed_screen.animate().cancel();
            ed_screen.setScaleX(0.97f);
            ed_screen.setScaleY(0.97f);
            ed_screen.setAlpha(0.85f);
            ed_screen.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .alpha(1.0f)
                    .setDuration(120)
                    .start();
        }
    }

    private void setScreen(CharSequence text) {
        animateScreenSubtle();
        ed_screen.setText(text);
    }

    private void appendScreen(CharSequence text) {
        animateScreenSubtle();
        String current = ed_screen.getText().toString();
        String updated = current + text;
        ed_screen.setText(updated);
    }

    private void calculateResult(String expression) {
        try {
            double result = Calculator.evaluate(expression);

            if (Double.isNaN(result) || Double.isInfinite(result)) {
                setScreen("Error");
                Toast.makeText(this, "Math Error", Toast.LENGTH_SHORT).show();
                return;
            }

            String resultStr;
            if (result == (long) result) {
                resultStr = String.valueOf((long) result);
            } else {
                resultStr = String.valueOf(result);
                if (resultStr.contains(".")) {
                    resultStr = resultStr.replaceAll("0+$", "").replaceAll("\\.$", "");
                }
            }

            tv_expression.setText(expression);
            setScreen(resultStr);
            isResultShown = true;

        } catch (ArithmeticException e) {
            setScreen("Error");
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            setScreen("Error");
        }
    }
}