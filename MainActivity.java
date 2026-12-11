package com.screensharepro.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private int selectedMode = 0; // 0 = crop to fill, 1 = stretch
    private Button cropButton;
    private Button stretchButton;
    private TextView modeDescription;

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int strokeColor, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (strokeColor != Color.TRANSPARENT) d.setStroke(dp(1), strokeColor);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16), dp(16), dp(16), dp(16));
        c.setBackground(shape(Color.rgb(25, 43, 70), Color.rgb(57, 91, 133), 20));
        return c;
    }

    private void addGap(LinearLayout parent, int height) {
        View v = new View(this);
        parent.addView(v, new LinearLayout.LayoutParams(1, dp(height)));
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(8, 17, 33));
        getWindow().setNavigationBarColor(Color.rgb(8, 17, 33));
        getWindow().getDecorView().setSystemUiVisibility(0);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(28), dp(20), dp(24));
        page.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(7, 18, 38), Color.rgb(13, 47, 83), Color.rgb(8, 17, 33)}
        ));
        scroll.addView(page);
        setContentView(scroll);

        TextView brand = text("◉  SCREEN SHARE PRO", 20, Color.WHITE, true);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        page.addView(brand);
        addGap(page, 24);

        TextView title = text("اعرض شاشة هاتفك على التلفزيون", 23, Color.WHITE, true);
        page.addView(title);
        addGap(page, 8);
        TextView subtitle = text("اتصل بتلفزيون Toshiba باستخدام مشاركة الشاشة الموجودة في هاتفك.", 14, Color.rgb(194, 211, 232), false);
        page.addView(subtitle);
        addGap(page, 22);

        LinearLayout connectCard = card();
        connectCard.addView(text("جاهز للاتصال", 19, Color.WHITE, true));
        addGap(connectCard, 8);
        connectCard.addView(text("تأكد أن التلفزيون على صفحة Screen Mirroring وأن الهاتف والتلفزيون متوافقان.", 14, Color.rgb(205, 220, 238), false));
        addGap(connectCard, 16);

        Button connect = new Button(this);
        connect.setText("فتح إعدادات مشاركة الشاشة");
        connect.setTextSize(16);
        connect.setTextColor(Color.WHITE);
        connect.setAllCaps(false);
        connect.setBackground(shape(Color.rgb(28, 130, 230), Color.TRANSPARENT, 14));
        connect.setOnClickListener(v -> openCastSettings());
        connectCard.addView(connect, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(54)));
        page.addView(connectCard);

        addGap(page, 20);
        LinearLayout modeCard = card();
        modeCard.addView(text("اختيار طريقة العرض", 19, Color.WHITE, true));
        addGap(modeCard, 8);
        modeCard.addView(text("هذه الاختيارات تخص الصور والفيديوهات التي يعرضها التطبيق. لا تغيّر أبعاد بث Miracast الأصلي.", 13, Color.rgb(205, 220, 238), false));
        addGap(modeCard, 14);

        cropButton = new Button(this);
        cropButton.setAllCaps(false);
        cropButton.setText("ملء الشاشة — قص الأطراف");
        cropButton.setOnClickListener(v -> selectMode(0));
        modeCard.addView(cropButton, new LinearLayout.LayoutParams(-1, dp(50)));

        addGap(modeCard, 8);
        stretchButton = new Button(this);
        stretchButton.setAllCaps(false);
        stretchButton.setText("تمديد الصورة — قد تتغير النسب");
        stretchButton.setOnClickListener(v -> selectMode(1));
        modeCard.addView(stretchButton, new LinearLayout.LayoutParams(-1, dp(50)));

        addGap(modeCard, 12);
        modeDescription = text("", 13, Color.rgb(205, 220, 238), false);
        modeCard.addView(modeDescription);
        page.addView(modeCard);
        selectMode(0);

        addGap(page, 18);
        LinearLayout help = card();
        help.addView(text("طريقة الاتصال", 18, Color.WHITE, true));
        addGap(help, 8);
        help.addView(text("١. افتح Screen Mirroring في التلفزيون.\n٢. اضغط زر فتح إعدادات مشاركة الشاشة هنا.\n٣. اختر Smart TV من قائمة الهاتف إذا ظهر.\n٤. وافق على طلب الاتصال من التلفزيون إن ظهر.", 14, Color.rgb(205, 220, 238), false));
        page.addView(help);

        addGap(page, 18);
        TextView note = text("ملاحظة: ظهور التلفزيون في القائمة يعتمد على دعم الهاتف والتلفزيون لبروتوكول البث. التطبيق لا يستطيع إجبار التلفزيون على إزالة الحواف السوداء.", 12, Color.rgb(166, 190, 216), false);
        page.addView(note);
    }

    private void selectMode(int mode) {
        selectedMode = mode;
        boolean crop = mode == 0;
        cropButton.setTextColor(Color.WHITE);
        stretchButton.setTextColor(Color.WHITE);
        cropButton.setBackground(shape(crop ? Color.rgb(28, 130, 230) : Color.rgb(39, 62, 91), Color.rgb(82, 119, 160), 12));
        stretchButton.setBackground(shape(!crop ? Color.rgb(28, 130, 230) : Color.rgb(39, 62, 91), Color.rgb(82, 119, 160), 12));
        modeDescription.setText(crop
            ? "الوضع المحدد: يملأ الإطار بقص أجزاء قد تكون من أطراف الصورة. يطبّق على محتوى التطبيق فقط."
            : "الوضع المحدد: يمدد الصورة لتملأ الإطار، وقد يجعل الأشخاص أو العناصر أعرض أو أطول. يطبّق على محتوى التطبيق فقط.");
    }

    private void openCastSettings() {
        Intent[] intents = new Intent[] {
            new Intent("android.settings.WIFI_DISPLAY_SETTINGS"),
            new Intent(Settings.ACTION_CAST_SETTINGS),
            new Intent(Settings.ACTION_SETTINGS)
        };
        for (Intent intent : intents) {
            try {
                startActivity(intent);
                return;
            } catch (Exception ignored) { }
        }
        Toast.makeText(this, "افتح إعدادات الهاتف ثم ابحث عن Cast أو مشاركة الشاشة.", Toast.LENGTH_LONG).show();
    }
}
