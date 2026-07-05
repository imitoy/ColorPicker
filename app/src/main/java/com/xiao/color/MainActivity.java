package com.xiao.color;

import Helper.Copy;
import Helper.Hex;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    public static final String[] hexArray = {
        "0", "1", "2", "3", "4", "5", "6", "7",
        "8", "9", "A", "B", "C", "D", "E", "F"
    };

    public int red;
    public int green;
    public int blue;
    public String reds;
    public String greens;
    public String blues;
    public String code;   // #cXXXXXX (带c前缀)
    public String code2;  // #XXXXXX (标准十六进制)
    public TextView tv;

    /**
     * 将 0-255 的整数值转换为两位十六进制字符串
     */
    public String byteToHex(int value) {
        if (value < 0) {
            value += 256;
        }
        return hexArray[value / 16] + hexArray[value % 16];
    }

    /**
     * 更新预览文本颜色、code/code2 代码以及复制按钮的文字
     */
    public void ChangeTextColor() {
        try {
            String hexColor = "#" + reds + greens + blues;
            tv.setBackgroundColor(Color.parseColor(hexColor));

            code = "#c" + reds + greens + blues;
            code2 = "#" + reds + greens + blues;

            ((Button) findViewById(R.id.mainButton)).setText("复制" + code);
            ((Button) findViewById(R.id.mainButton2)).setText("复制" + code2 + "(十六进制代码)");
        } catch (Exception e) {
            // ignore
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);

        tv = (TextView) findViewById(R.id.mainTextView);
        SeekBar redSeekBar = (SeekBar) findViewById(R.id.RedSeekBar);
        SeekBar blueSeekBar = (SeekBar) findViewById(R.id.BlueSeekBar);
        SeekBar greenSeekBar = (SeekBar) findViewById(R.id.GreenSeekBar);

        // 初始化为白色
        reds = "FF";
        greens = "FF";
        blues = "FF";
        code = "#c" + reds + greens + blues;
        code2 = "#" + reds + greens + blues;

        // --- 红色滑块 ---
        redSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                try {
                    red = progress;
                    reds = Hex.ByteToHex(progress);
                    ChangeTextColor();
                    ((EditText) findViewById(R.id.mainEditText1)).setText(String.valueOf(progress));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        // --- 绿色滑块 ---
        greenSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                green = progress;
                greens = byteToHex(progress);
                ChangeTextColor();
                ((EditText) findViewById(R.id.mainEditText2)).setText(String.valueOf(progress));
            }
        });

        // --- 蓝色滑块 ---
        blueSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                blue = progress;
                blues = byteToHex(progress);
                ChangeTextColor();
                ((EditText) findViewById(R.id.mainEditText3)).setText(String.valueOf(progress));
            }
        });

        // --- 数字输入框 (初始不可编辑，仅显示) ---
        EditText editText1 = (EditText) findViewById(R.id.mainEditText1);
        EditText editText2 = (EditText) findViewById(R.id.mainEditText2);
        EditText editText3 = (EditText) findViewById(R.id.mainEditText3);
        editText1.setFocusable(false);
        editText2.setFocusable(false);
        editText3.setFocusable(false);

        editText1.addTextChangedListener(new EditChange(this, R.id.mainEditText1, R.id.RedSeekBar));
        editText2.addTextChangedListener(new EditChange(this, R.id.mainEditText2, R.id.GreenSeekBar));
        editText3.addTextChangedListener(new EditChange(this, R.id.mainEditText3, R.id.BlueSeekBar));
    }

    /**
     * EditText 文本变化监听器：自动同步滑块位置，限制最大 255
     */
    public class EditChange implements TextWatcher {
        public EditText et;
        public SeekBar seekBar;
        private final MainActivity activity;

        public EditChange(MainActivity activity, int editTextId, int seekBarId) {
            this.activity = activity;
            this.et = (EditText) activity.findViewById(editTextId);
            this.seekBar = (SeekBar) activity.findViewById(seekBarId);
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void afterTextChanged(Editable s) {
            int value = Integer.parseInt(s.toString());
            if (value > 255) {
                et.setText(String.valueOf(255));
            }
            seekBar.setProgress(Integer.parseInt(et.getText().toString()));
        }
    }

    /**
     * 通用的加减按钮点击逻辑
     * @param editTextId  EditText 的 ID
     * @param seekBarId   SeekBar 的 ID
     * @param delta       增量（-1 或 +1）
     */
    public void clickButton(int editTextId, int seekBarId, int delta) {
        try {
            EditText et = (EditText) findViewById(editTextId);
            int newValue = Integer.parseInt(et.getText().toString()) + delta;
            if (newValue > 255) {
                et.setText(String.valueOf(255));
            } else if (newValue < 0) {
                et.setText(String.valueOf(0));
            } else {
                et.setText(String.valueOf(newValue));
            }
            ((SeekBar) findViewById(seekBarId)).setProgress(newValue);
        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /** 红色 - */
    public void r1(View view) { clickButton(R.id.mainEditText1, R.id.RedSeekBar, -1); }
    /** 红色 + */
    public void r2(View view) { clickButton(R.id.mainEditText1, R.id.RedSeekBar, 1); }
    /** 绿色 - */
    public void g1(View view) { clickButton(R.id.mainEditText2, R.id.GreenSeekBar, -1); }
    /** 绿色 + */
    public void g2(View view) { clickButton(R.id.mainEditText2, R.id.GreenSeekBar, 1); }
    /** 蓝色 - */
    public void b1(View view) { clickButton(R.id.mainEditText3, R.id.BlueSeekBar, -1); }
    /** 蓝色 + */
    public void b2(View view) { clickButton(R.id.mainEditText3, R.id.BlueSeekBar, 1); }

    /** 复制带c前缀的颜色代码（#cFFFFFF） */
    public void buttonClick(View view) {
        Copy.Copy(code, this);
    }

    /** 复制标准十六进制颜色代码（#FFFFFF） */
    public void button2Click(View view) {
        Copy.Copy(code2, this);
    }

    /** 打开帮助页面 */
    public void help(View view) {
        try {
            startActivity(new Intent(this, Help.class));
        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /** Toast 快捷方法 */
    public void print(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    /** 检查权限 */
    public boolean hasPermission(String permission) {
        return checkSelfPermission(permission) == 0;
    }

    /** 记忆/存储按钮（预留功能，请求存储权限） */
    public void remember(View view) {
        if (hasPermission("android.permission.WRITE_EXTERNAL_STORAGE")) {
            print("3");
        } else {
            new AlertDialog.Builder(this)
                .setTitle("我们需要存储权限")
                .setMessage("存储权限为了您存储预定好的颜色代码，以便下次使用。")
                .setNegativeButton("取消", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}
                })
                .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        requestPermissions(new String[]{
                            "android.permission.WRITE_EXTERNAL_STORAGE",
                            "android.permission.MOUNT_UNMOUNT_FILESYSTEMS"
                        }, 0);
                    }
                })
                .create()
                .show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        new AlertDialog.Builder(this)
            .setTitle("我们需要存储权限")
            .setMessage("存储权限为了您存储预定好的颜色代码，以便下次使用。")
            .setNegativeButton("取消", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}
            })
            .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    requestPermissions(new String[]{
                        "android.permission.WRITE_EXTERNAL_STORAGE",
                        "android.permission.MOUNT_UNMOUNT_FILESYSTEMS"
                    }, 0);
                }
            })
            .create()
            .show();
    }
}
