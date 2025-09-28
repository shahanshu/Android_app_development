package com.example.list_view; // Make sure this matches your actual package name

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView textViewResult;

    private Button button0, button1, button2, button3, button4, button5, button6, button7, button8, button9;
    private Button buttonAdd, buttonSubtract, buttonMultiply, buttonDivide;
    private Button buttonEquals, buttonDecimal, buttonAC, buttonPlusMinus, buttonPercent;

    private String currentInput = "0";
    private Double operand1 = null;
    private String pendingOperation = null;
    private boolean clearDisplayOnNextDigit = false;

    // Formatter to remove trailing zeros after decimal point if they are zero
    private DecimalFormat decimalFormat = new DecimalFormat("#.##########");


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // EdgeToEdge.enable(this); // Keep or remove based on your preference/testing
        setContentView(R.layout.activity_main);

        // Initialize TextView
        textViewResult = findViewById(R.id.textView_result);

        // Initialize Number Buttons
        button0 = findViewById(R.id.button_0);
        button1 = findViewById(R.id.button_1);
        button2 = findViewById(R.id.button_2);
        button3 = findViewById(R.id.button_3);
        button4 = findViewById(R.id.button_4);
        button5 = findViewById(R.id.button_5);
        button6 = findViewById(R.id.button_6);
        button7 = findViewById(R.id.button_7);
        button8 = findViewById(R.id.button_8);
        button9 = findViewById(R.id.button_9);

        // Initialize Operator Buttons
        buttonAdd = findViewById(R.id.button_add);
        buttonSubtract = findViewById(R.id.button_subtract);
        buttonMultiply = findViewById(R.id.button_multiply);
        buttonDivide = findViewById(R.id.button_divide);

        // Initialize Other Buttons
        buttonEquals = findViewById(R.id.button_equals);
        buttonDecimal = findViewById(R.id.button_decimal);
        buttonAC = findViewById(R.id.button_ac);
        buttonPlusMinus = findViewById(R.id.button_plus_minus);
        buttonPercent = findViewById(R.id.button_percent);

        // Set OnClickListener for all buttons
        button0.setOnClickListener(this);
        button1.setOnClickListener(this);
        button2.setOnClickListener(this);
        button3.setOnClickListener(this);
        button4.setOnClickListener(this);
        button5.setOnClickListener(this);
        button6.setOnClickListener(this);
        button7.setOnClickListener(this);
        button8.setOnClickListener(this);
        button9.setOnClickListener(this);

        buttonAdd.setOnClickListener(this);
        buttonSubtract.setOnClickListener(this);
        buttonMultiply.setOnClickListener(this);
        buttonDivide.setOnClickListener(this);

        buttonEquals.setOnClickListener(this);
        buttonDecimal.setOnClickListener(this);
        buttonAC.setOnClickListener(this);
        buttonPlusMinus.setOnClickListener(this);
        buttonPercent.setOnClickListener(this);

        updateDisplay(); // Initialize display with "0"

        // Handle Window Insets if EdgeToEdge is enabled
        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, v.getPaddingTop(), systemBars.right, systemBars.bottom); // Adjust padding as needed
                return insets;
            });
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        // Number Buttons
        if (id == R.id.button_0 || id == R.id.button_1 || id == R.id.button_2 || id == R.id.button_3 ||
                id == R.id.button_4 || id == R.id.button_5 || id == R.id.button_6 || id == R.id.button_7 ||
                id == R.id.button_8 || id == R.id.button_9) {
            handleNumberInput(((Button) v).getText().toString());
        }
        // Decimal Button
        else if (id == R.id.button_decimal) {
            handleDecimalInput();
        }
        // Operator Buttons
        else if (id == R.id.button_add || id == R.id.button_subtract || id == R.id.button_multiply || id == R.id.button_divide) {
            handleOperatorInput(((Button) v).getText().toString());
        }
        // Equals Button
        else if (id == R.id.button_equals) {
            handleEqualsInput();
        }
        // AC Button
        else if (id == R.id.button_ac) {
            handleClearInput();
        }
        // +/- Button
        else if (id == R.id.button_plus_minus) {
            handlePlusMinusInput();
        }
        // % Button
        else if (id == R.id.button_percent) {
            handlePercentInput();
        }

        updateDisplay();
    }

    private void handleNumberInput(String number) {
        if (clearDisplayOnNextDigit || currentInput.equals("0")) {
            currentInput = number;
            clearDisplayOnNextDigit = false;
        } else {
            // Prevent excessively long numbers (optional)
            if (currentInput.length() < 15) {
                currentInput += number;
            }
        }
        // After typing a number, AC should change to C (optional enhancement not implemented here)
        // buttonAC.setText("C");
    }

    private void handleDecimalInput() {
        if (clearDisplayOnNextDigit) {
            currentInput = "0.";
            clearDisplayOnNextDigit = false;
        } else if (!currentInput.contains(".")) {
            currentInput += ".";
        }
        // buttonAC.setText("C");
    }

    private void handleOperatorInput(String operator) {
        // Use the correct symbols if needed for calculation logic later
        String operationSymbol = operator;
        if (operator.equals("×")) operationSymbol = "*";
        if (operator.equals("÷")) operationSymbol = "/";

        try {
            double currentNumber = Double.parseDouble(currentInput);

            // If there's already an operand1 and a pending operation, calculate first
            if (operand1 != null && pendingOperation != null) {
                if (!clearDisplayOnNextDigit) { // Avoid calculating if user presses operators consecutively
                    operand1 = performCalculation(operand1, currentNumber, pendingOperation);
                    currentInput = formatResult(operand1);
                }
            } else {
                operand1 = currentNumber;
            }

            pendingOperation = operationSymbol;
            clearDisplayOnNextDigit = true;

        } catch (NumberFormatException e) {
            handleClearInput(); // Reset on error
            currentInput = "Error";
        } catch (ArithmeticException e) {
            handleClearInput(); // Reset on error
            currentInput = "Error";
        }
    }

    private void handleEqualsInput() {
        if (operand1 != null && pendingOperation != null) {
            try {
                double currentNumber = Double.parseDouble(currentInput);
                double result = performCalculation(operand1, currentNumber, pendingOperation);
                currentInput = formatResult(result);
                operand1 = null; // Calculation complete
                pendingOperation = null;
                clearDisplayOnNextDigit = true; // Next number starts fresh
            } catch (NumberFormatException e) {
                handleClearInput();
                currentInput = "Error";
            } catch (ArithmeticException e) {
                handleClearInput();
                currentInput = "Error";
            }
        }
        // If equals is pressed without a pending operation, do nothing or repeat last op (not implemented)
    }

    private void handleClearInput() {
        currentInput = "0";
        operand1 = null;
        pendingOperation = null;
        clearDisplayOnNextDigit = false;
        // buttonAC.setText("AC"); // Reset AC button text
    }

    private void handlePlusMinusInput() {
        if (currentInput.equals("Error") || currentInput.equals("NaN")) return;
        try {
            double currentValue = Double.parseDouble(currentInput);
            if (currentValue != 0) { // Don't change sign of zero
                currentValue *= -1;
                currentInput = formatResult(currentValue);
            }
            clearDisplayOnNextDigit = false; // Allow further editing of the negated number
        } catch (NumberFormatException e) {
            // Ignore if current input is not a valid number
        }
    }

    private void handlePercentInput() {
        if (currentInput.equals("Error") || currentInput.equals("NaN")) return;
        try {
            double currentValue = Double.parseDouble(currentInput);
            currentValue /= 100.0;
            currentInput = formatResult(currentValue);
            // Typically, after %, the calculation might end or continue differently
            // For simplicity, we just display the percentage value
            clearDisplayOnNextDigit = true;
            operand1 = null; // Clear pending operation after %
            pendingOperation = null;
        } catch (NumberFormatException e) {
            // Ignore if current input is not a valid number
        }
    }


    private double performCalculation(double op1, double op2, String operation) throws ArithmeticException {
        switch (operation) {
            case "+":
                return op1 + op2;
            case "-":
                return op1 - op2;
            case "*": // Use "*" internally
                return op1 * op2;
            case "/": // Use "/" internally
                if (op2 == 0) {
                    throw new ArithmeticException("Division by zero");
                }
                return op1 / op2;
            default:
                return op2; // Should not happen
        }
    }

    private String formatResult(double result) {
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            return "Error";
        }
        // Use DecimalFormat to avoid scientific notation and remove trailing .0
        return decimalFormat.format(result);
    }


    private void updateDisplay() {
        textViewResult.setText(currentInput);
    }
}