package com.example.sequentialcalculator; // Change this to your actual package name

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Stack;

public class MainActivity extends AppCompatActivity {

    private TextView display;
    private StringBuilder currentExpression = new StringBuilder();
    private ArrayList<String> history = new ArrayList<>();
    private boolean isResultDisplayed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        display = findViewById(R.id.display);

        // Digits
        int[] digits = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9};
        View.OnClickListener digitClick = v -> {
            if (isResultDisplayed) {
                currentExpression.setLength(0);
                isResultDisplayed = false;
            }
            currentExpression.append(((Button) v).getText());
            updateDisplay();
        };
        for (int id : digits) findViewById(id).setOnClickListener(digitClick);

        // Operators
        setupOp(R.id.btnAdd, " + ");
        setupOp(R.id.btnSub, " - ");
        setupOp(R.id.btnMul, " * ");
        setupOp(R.id.btnDiv, " / ");
        setupOp(R.id.btnPower, " ^ ");

        // Clear
        findViewById(R.id.btnC).setOnClickListener(v -> {
            currentExpression.setLength(0);
            display.setText("0");
        });

        // Equals (Part 3 Logic)
        findViewById(R.id.btnEquals).setOnClickListener(v -> {
            try {
                String result = String.valueOf(evaluate(currentExpression.toString()));
                history.add(currentExpression.toString() + " = " + result);
                currentExpression.setLength(0);
                currentExpression.append(result);
                updateDisplay();
                isResultDisplayed = true;
            } catch (Exception e) {
                display.setText("Error");
                currentExpression.setLength(0);
            }
        });

        // Base Conversion (Part 2.2)
        findViewById(R.id.btnBin).setOnClickListener(v -> convertBase(2));
        findViewById(R.id.btnHex).setOnClickListener(v -> convertBase(16));

        // History (Simple Toast version for one-screen demo)
        findViewById(R.id.btnHistory).setOnClickListener(v -> {
            if (history.isEmpty()) Toast.makeText(this, "No History", Toast.LENGTH_SHORT).show();
            else Toast.makeText(this, history.get(history.size()-1), Toast.LENGTH_LONG).show();
        });
    }

    private void setupOp(int id, String op) {
        findViewById(id).setOnClickListener(v -> {
            isResultDisplayed = false;
            currentExpression.append(op);
            updateDisplay();
        });
    }

    private void updateDisplay() {
        display.setText(currentExpression.length() == 0 ? "0" : currentExpression.toString());
    }

    private void convertBase(int base) {
        try {
            int val = (int) Double.parseDouble(display.getText().toString());
            if (base == 2) display.setText(Integer.toBinaryString(val));
            else if (base == 16) display.setText(Integer.toHexString(val).toUpperCase());
        } catch (Exception e) { display.setText("Error"); }
    }

    // --- PART 3: SHUNTING-YARD EVALUATOR ---
    public double evaluate(String expression) {
        String[] tokens = expression.split(" ");
        Stack<Double> values = new Stack<>();
        Stack<String> ops = new Stack<>();

        for (String token : tokens) {
            if (token.isEmpty()) continue;
            if (Character.isDigit(token.charAt(0)) || (token.length() > 1 && token.charAt(0) == '-')) {
                values.push(Double.parseDouble(token));
            } else {
                while (!ops.empty() && hasPrecedence(token, ops.peek())) {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()));
                }
                ops.push(token);
            }
        }
        while (!ops.empty()) values.push(applyOp(ops.pop(), values.pop(), values.pop()));
        return values.pop();
    }

    private boolean hasPrecedence(String op1, String op2) {
        if (op2.equals("(") || op2.equals(")")) return false;
        if ((op1.equals("*") || op1.equals("/") || op1.equals("^")) && (op2.equals("+") || op2.equals("-"))) return false;
        return true;
    }

    private double applyOp(String op, double b, double a) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": if (b == 0) throw new ArithmeticException(); return a / b;
            case "^": return Math.pow(a, b);
        }
        return 0;
    }
}