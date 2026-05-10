package com.huynhngocnhuy.k234112eapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// [Sự kiện 4] Activity as Listener: Activity tự implements View.OnClickListener
public class CalculatorMainActivity extends AppCompatActivity implements View.OnClickListener {

    EditText edtFormula;
    Button btnCalculate, btnDel, btnC, btnCE, btnDigit;
    Button btn1x, btnx2, btnSqrt;
    SignToggleButton btnPlusMinus; // [Sự kiện 6] View Subclassing

    double firstNumber = 0;
    String operator = "";
    boolean operatorJustPressed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calculator_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addViews();
        addEvents();
    }

    private void addViews() {
        edtFormula   = findViewById(R.id.edtFormula);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnDel       = findViewById(R.id.tnDel);
        btnC         = findViewById(R.id.btnC);
        btnCE        = findViewById(R.id.btnCE);
        btnDigit     = findViewById(R.id.btnDigit);
        btn1x        = findViewById(R.id.btn1_x);
        btnx2        = findViewById(R.id.btnx_2);
        btnSqrt      = findViewById(R.id.btn_square_x);
        btnPlusMinus = findViewById(R.id.btnPlus_Minus);
    }

    private void addEvents() {
        // [Sự kiện 2] Anonymous Listener — nút "="
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateResult();
            }
        });

        // [Sự kiện 3] Variable as Listener — nút "Del" (xóa ký tự cuối)
        View.OnClickListener delListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String current = edtFormula.getText().toString();
                if (current.length() > 0) {
                    edtFormula.setText(current.substring(0, current.length() - 1));
                    operatorJustPressed = false;
                }
            }
        };
        btnDel.setOnClickListener(delListener);

        // [Sự kiện 4] Activity as Listener — nút "C" và "CE" (gọi this.onClick bên dưới)
        btnC.setOnClickListener(this);
        btnCE.setOnClickListener(this);

        // [Sự kiện 5] Explicit Class as Listener — nút "%"
        Button btnPercent = findViewById(R.id.btnPercent);
        btnPercent.setOnClickListener(new PercentListener(edtFormula, this));

        // [Sự kiện 6] View Subclassing — nút "+/-" (xử lý trong SignToggleButton.setDisplay)
        btnPlusMinus.setDisplay(edtFormula);

        // Nút thập phân "."
        btnDigit.setOnClickListener(v -> {
            if (operatorJustPressed) {
                edtFormula.setText("0.");
                operatorJustPressed = false;
                return;
            }
            String current = edtFormula.getText().toString();
            if (!current.contains(".")) {
                edtFormula.setText(current.isEmpty() ? "0." : current + ".");
            }
        });

        // Nút 1/x
        btn1x.setOnClickListener(v -> {
            String display = edtFormula.getText().toString();
            if (!display.isEmpty()) {
                try {
                    double val = Double.parseDouble(display);
                    if (val == 0) {
                        edtFormula.setText("Lỗi: 1/0");
                    } else {
                        edtFormula.setText(formatResult(1.0 / val));
                        operatorJustPressed = true;
                    }
                } catch (NumberFormatException ignored) {}
            }
        });

        // Nút x^2
        btnx2.setOnClickListener(v -> {
            String display = edtFormula.getText().toString();
            if (!display.isEmpty()) {
                try {
                    double val = Double.parseDouble(display);
                    edtFormula.setText(formatResult(val * val));
                    operatorJustPressed = true;
                } catch (NumberFormatException ignored) {}
            }
        });

        // Nút Sqrt(x)
        btnSqrt.setOnClickListener(v -> {
            String display = edtFormula.getText().toString();
            if (!display.isEmpty()) {
                try {
                    double val = Double.parseDouble(display);
                    if (val < 0) {
                        edtFormula.setText("Lỗi: căn âm");
                    } else {
                        edtFormula.setText(formatResult(Math.sqrt(val)));
                        operatorJustPressed = true;
                    }
                } catch (NumberFormatException ignored) {}
            }
        });
    }

    // [Sự kiện 4] Activity as Listener — implement onClick cho "C" và "CE"
    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnC) {
            edtFormula.setText("0");
            firstNumber = 0;
            operator = "";
            operatorJustPressed = false;
        } else if (id == R.id.btnCE) {
            edtFormula.setText("");
        }
    }

    // [Sự kiện 1] onClick XML — xử lý nút số 0-9 và phép tính cơ bản +, -, *, :
    public void processInputData(View view) {
        Button btn = (Button) view;
        String val = btn.getText().toString();

        if (val.equals("+") || val.equals("-") || val.equals("*") || val.equals(":")) {
            String display = edtFormula.getText().toString();
            if (!display.isEmpty()) {
                try {
                    firstNumber = Double.parseDouble(display);
                } catch (NumberFormatException ignored) {}
                operator = val;
                operatorJustPressed = true;
            }
        } else {
            // Nhập chữ số
            if (operatorJustPressed) {
                edtFormula.setText(val);
                operatorJustPressed = false;
            } else {
                String old = edtFormula.getText().toString();
                edtFormula.setText("0".equals(old) ? val : old + val);
            }
        }
    }

    private void calculateResult() {
        if (operator.isEmpty()) return;
        String display = edtFormula.getText().toString();
        if (display.isEmpty()) return;

        double secondNumber;
        try {
            secondNumber = Double.parseDouble(display);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Lỗi nhập liệu!", Toast.LENGTH_SHORT).show();
            return;
        }

        double result;
        switch (operator) {
            case "+": result = firstNumber + secondNumber; break;
            case "-": result = firstNumber - secondNumber; break;
            case "*": result = firstNumber * secondNumber; break;
            case ":":
                if (secondNumber == 0) {
                    edtFormula.setText("Lỗi: chia cho 0");
                    operator = "";
                    return;
                }
                result = firstNumber / secondNumber;
                break;
            default: return;
        }

        edtFormula.setText(formatResult(result));
        firstNumber = result;
        operator = "";
        operatorJustPressed = true;
    }

    private String formatResult(double result) {
        if (Double.isInfinite(result) || Double.isNaN(result)) return "Lỗi";
        return (result == (long) result)
                ? String.valueOf((long) result)
                : String.valueOf(result);
    }
}
