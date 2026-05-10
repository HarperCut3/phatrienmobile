package com.huynhngocnhuy.k234112eapp;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.EditText;

import androidx.appcompat.widget.AppCompatButton;

// [Sự kiện 6] View Subclassing — subclass của View tự đăng ký và xử lý sự kiện click bên trong
public class SignToggleButton extends AppCompatButton {

    private EditText targetDisplay;

    public SignToggleButton(Context context) {
        super(context);
    }

    public SignToggleButton(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public SignToggleButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    // Gọi sau khi layout được inflate để liên kết với màn hình hiển thị
    public void setDisplay(EditText display) {
        this.targetDisplay = display;
        setOnClickListener(v -> {
            if (targetDisplay == null) return;
            String current = targetDisplay.getText().toString();
            if (current.isEmpty() || current.equals("0") || current.startsWith("Lỗi")) return;
            targetDisplay.setText(current.startsWith("-")
                    ? current.substring(1)
                    : "-" + current);
        });
    }
}
