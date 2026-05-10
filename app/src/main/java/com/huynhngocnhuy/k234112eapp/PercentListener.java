package com.huynhngocnhuy.k234112eapp;

import android.content.Context;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

// [Sự kiện 5] Explicit Class as Listener — lớp riêng implement View.OnClickListener
public class PercentListener implements View.OnClickListener {

    private final EditText edtFormula;
    private final Context context;

    public PercentListener(EditText edtFormula, Context context) {
        this.edtFormula = edtFormula;
        this.context = context;
    }

    @Override
    public void onClick(View v) {
        String current = edtFormula.getText().toString();
        if (current.isEmpty()) return;
        try {
            double val = Double.parseDouble(current);
            double result = val / 100.0;
            edtFormula.setText(result == (long) result
                    ? String.valueOf((long) result)
                    : String.valueOf(result));
        } catch (NumberFormatException e) {
            Toast.makeText(context, "Không thể tính %", Toast.LENGTH_SHORT).show();
        }
    }
}
