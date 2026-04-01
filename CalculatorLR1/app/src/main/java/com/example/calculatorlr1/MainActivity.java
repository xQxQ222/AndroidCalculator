package com.example.calculatorlr1;

import android.os.Bundle;
import android.util.DisplayMetrics;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView resultView;
    private MemoryHolder memoryHolder;

    private double firstOperand = Double.NaN;
    private String currentOperator = "";
    private boolean isNewOp = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        checkDisplayMetrics();

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        setupWindowInsets();

        resultView = findViewById(R.id.resultView);
        memoryHolder = MemoryHolder.getInstance();

        if (savedInstanceState != null) {
            firstOperand = savedInstanceState.getDouble("firstOperand");
            currentOperator = savedInstanceState.getString("currentOperator");
            isNewOp = savedInstanceState.getBoolean("isNewOp");
            resultView.setText(savedInstanceState.getString("resultText"));
        }

        setupNumberButtons();
        setupOperationButtons();
        setupEqualsButton();
        setupMemoryButtons();
        setupDeleteButtons();
        setupHorizontalButtonsFunctions();
        setupBackButton();

    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putDouble("firstOperand", firstOperand);
        outState.putString("currentOperator", currentOperator);
        outState.putBoolean("isNewOp", isNewOp);
        outState.putString("resultText", resultView.getText().toString());
    }

    private void checkDisplayMetrics() {
        DisplayMetrics display = getResources().getDisplayMetrics();
        boolean stop = (!(display.heightPixels >= 1920 & display.widthPixels >= 1080)) &&
                (!(display.heightPixels >= 1080 & display.widthPixels >= 1920));
        if (stop) {
            android.os.Process.killProcess(android.os.Process.myPid());
            System.exit(1);
        }
    }

    private void setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setupNumberButtons() {
        int[] numberIds = {
                R.id.number_0,
                R.id.number_1,
                R.id.number_2,
                R.id.number_3,
                R.id.number_4,
                R.id.number_5,
                R.id.number_6,
                R.id.number_7,
                R.id.number_8,
                R.id.number_9
        };

        for (int id : numberIds) {
            Button b = findViewById(id);
            if (b != null) {
                b.setOnClickListener(v -> {
                    String digit = b.getText().toString();
                    if (isNewOp || resultView.getText().toString().equals("0")) {
                        resultView.setText(digit);
                        isNewOp = false;
                    } else {
                        resultView.append(digit);
                    }
                });
            }
        }

        Button comma = findViewById(R.id.comma_button);
        comma.setOnClickListener(v -> {
            if (isNewOp) {
                resultView.setText("0.");
                isNewOp = false;
                return;
            }
            String text = resultView.getText().toString();
            if (!text.contains(".")) {
                resultView.append(".");
            }
        });
    }

    private void setupOperationButtons() {
        findViewById(R.id.plus_button).setOnClickListener(v -> handleOperator("+"));

        findViewById(R.id.minus_button).setOnClickListener(v -> handleOperator("-"));

        findViewById(R.id.multiply_button).setOnClickListener(v -> handleOperator("×"));

        findViewById(R.id.divide_button).setOnClickListener(v -> handleOperator("÷"));
    }

    private void setupEqualsButton() {
        findViewById(R.id.equals_button).setOnClickListener(v -> {
            if (!Double.isNaN(firstOperand) && !currentOperator.isEmpty()) {
                double secondOperand = getCurrentValue();
                try {
                    double result = calculate(firstOperand, secondOperand, currentOperator);
                    resultView.setText(formatValue(result));
                    firstOperand = Double.NaN;
                    currentOperator = "";
                    isNewOp = true;
                } catch (ArithmeticException e) {
                    showErrorDialog(e.getMessage());
                }
            }
        });
    }

    private void handleOperator(String operator) {
        double currentValue = getCurrentValue();
        if (!Double.isNaN(firstOperand) && !currentOperator.isEmpty() && !isNewOp) {
            try {
                firstOperand = calculate(firstOperand, currentValue, currentOperator);
                resultView.setText(formatValue(firstOperand));
            } catch (ArithmeticException e) {
                showErrorDialog(e.getMessage());
                return;
            }
        } else {
            firstOperand = currentValue;
        }
        currentOperator = operator;
        isNewOp = true;
    }

    private double calculate(double v1, double v2, String op) {
        return switch (op) {
            case "+" -> v1 + v2;
            case "-" -> v1 - v2;
            case "×" -> v1 * v2;
            case "÷" -> {
                if (v2 == 0) throw new ArithmeticException("Деление на ноль невозможно");
                yield v1 / v2;
            }
            case "%" -> {
                if (v2 == 0) throw new ArithmeticException("Деление на ноль невозможно");
                yield v1 % v2;
            }
            default -> v2;
        };
    }

    private void setupMemoryButtons() {
        findViewById(R.id.memory_save).setOnClickListener(v -> {
            double val = getCurrentValue();
            memoryHolder.saveValue(val);
            Toast.makeText(this, "Память (MS): " + formatValue(val), Toast.LENGTH_SHORT).show();
            isNewOp = true;
        });

        findViewById(R.id.memory_read).setOnClickListener(v -> {
            double val = memoryHolder.getMemoryValue();
            resultView.setText(formatValue(val));
            isNewOp = false;
        });

        findViewById(R.id.memory_clear).setOnClickListener(v -> {
            memoryHolder.clear();
            Toast.makeText(this, "Память очищена (MC)", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.memory_plus).setOnClickListener(v -> {
            double val = getCurrentValue();
            memoryHolder.addToMemory(val);
            Toast.makeText(this, "Добавлено в память (M+). Текущее значение: " + formatValue(memoryHolder.getMemoryValue()), Toast.LENGTH_SHORT).show();
            isNewOp = true;
        });

        findViewById(R.id.memory_minus).setOnClickListener(v -> {
            double val = getCurrentValue();
            memoryHolder.subtractFromMemory(val);
            Toast.makeText(this, "Вычтено из памяти (M-). Текущее значение: " + formatValue(memoryHolder.getMemoryValue()), Toast.LENGTH_SHORT).show();
            isNewOp = true;
        });
    }

    private void setupDeleteButtons() {
        findViewById(R.id.clear_text).setOnClickListener(v -> {
            resultView.setText("0");
            firstOperand = Double.NaN;
            currentOperator = "";
            isNewOp = true;
        });

        findViewById(R.id.backspace_button).setOnClickListener(v -> {
            if (isNewOp) return;
            String text = resultView.getText().toString();
            if (text.length() > 1) {
                String newText = text.substring(0, text.length() - 1);
                if (newText.equals("-")) newText = "0";
                resultView.setText(newText);
            } else {
                resultView.setText("0");
                isNewOp = true;
            }
        });
    }

    private void setupHorizontalButtonsFunctions() {
        if (findViewById(R.id.sin_button) != null) {
            findViewById(R.id.sin_button).setOnClickListener(v -> {
                double val = Math.sin(Math.toRadians(getCurrentValue()));
                resultView.setText(formatValue(val));
                isNewOp = true;
            });
        }
        if (findViewById(R.id.cos_button) != null) {
            findViewById(R.id.cos_button).setOnClickListener(v -> {
                double val = Math.cos(Math.toRadians(getCurrentValue()));
                resultView.setText(formatValue(val));
                isNewOp = true;
            });
        }
        if (findViewById(R.id.tg_button) != null) {
            findViewById(R.id.tg_button).setOnClickListener(v -> {
                double val = Math.tan(Math.toRadians(getCurrentValue()));
                resultView.setText(formatValue(val));
                isNewOp = true;
            });
        }
        if (findViewById(R.id.ctg_button) != null) {
            findViewById(R.id.ctg_button).setOnClickListener(v -> {
                double val = 1.0 / Math.tan(Math.toRadians(getCurrentValue()));
                resultView.setText(formatValue(val));
                isNewOp = true;
            });
        }
        if (findViewById(R.id.pi_button) != null) {
            findViewById(R.id.pi_button).setOnClickListener(v -> {
                resultView.setText(String.valueOf(Math.PI));
                isNewOp = false;
            });
        }
        if (findViewById(R.id.percent_button) != null) {
            findViewById(R.id.percent_button).setOnClickListener(v -> handleOperator("%"));
        }
    }

    private void setupBackButton() {
        findViewById(R.id.back_button).setOnClickListener(v -> finish());
    }

    private void showErrorDialog(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Ошибка")
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> {
                    resultView.setText("0");
                    firstOperand = Double.NaN;
                    currentOperator = "";
                    isNewOp = true;
                })
                .show();
    }

    private double getCurrentValue() {
        String text = resultView.getText().toString();
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String formatValue(double value) {
        if (Double.isNaN(value)) {
            return "Error";
        }
        if (Double.isInfinite(value)) {
            return "Inf";
        }
        if (value == (long) value) {
            return String.format(Locale.getDefault(), "%d", (long) value);
        }
        DecimalFormat df = new java.text.DecimalFormat("0.########",
                new java.text.DecimalFormatSymbols(Locale.US));
        df.setRoundingMode(RoundingMode.HALF_UP);
        return df.format(value);
    }
}
