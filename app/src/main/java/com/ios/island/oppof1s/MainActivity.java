package com.ios.island.oppof1s;

import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.provider.Settings;
import android.transition.TransitionManager;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private WindowManager wm;
    private FrameLayout statusBarOverlay, islandPill;
    private LinearLayout controlCenter, musicRow;
    private TextView islandText;
    private FrameLayout.LayoutParams pillParams;
    private GradientDrawable pillBg;
    private boolean expanded = false;
    private boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("IslandPrefs", MODE_PRIVATE);
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        // 1. REAL iOS OLED DARK SETTINGS UI
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#000000"));

        LinearLayout mainUI = new LinearLayout(this);
        mainUI.setOrientation(LinearLayout.VERTICAL);
        mainUI.setPadding(45, 55, 45, 55);
        scroll.addView(mainUI);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("Dynamic Island");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28f);
        title.setTypeface(null, Typeface.BOLD);
        mainUI.addView(title);

        TextView subTitle = new TextView(this);
        subTitle.setText("iOS 27 Control & Notch • Oppo F1s Edition");
        subTitle.setTextColor(Color.parseColor("#8E8E93"));
        subTitle.setTextSize(13f);
        subTitle.setPadding(0, 5, 0, 40);
        mainUI.addView(subTitle);

        // Action Card
        GradientDrawable cardBg1 = new GradientDrawable();
        cardBg1.setColor(Color.parseColor("#1C1C1E"));
        cardBg1.setCornerRadius(35f);

        LinearLayout actionCard = new LinearLayout(this);
        actionCard.setOrientation(LinearLayout.VERTICAL);
        actionCard.setBackground(cardBg1);
        actionCard.setPadding(35, 35, 35, 35);

        GradientDrawable blueBtnBg = new GradientDrawable();
        blueBtnBg.setColor(Color.parseColor("#0A84FF"));
        blueBtnBg.setCornerRadius(25f);

        Button permBtn = new Button(this);
        permBtn.setText("1. Allow System Brightness");
        permBtn.setTextColor(Color.WHITE);
        permBtn.setBackground(blueBtnBg);
        permBtn.setAllCaps(false);
        permBtn.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        });
        actionCard.addView(permBtn);

        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(1, 25));
        actionCard.addView(spacer);

        GradientDrawable greenBtnBg = new GradientDrawable();
        greenBtnBg.setColor(Color.parseColor("#30D158"));
        greenBtnBg.setCornerRadius(25f);

        Button startBtn = new Button(this);
        startBtn.setText("2. Turn On Dynamic Island");
        startBtn.setTextColor(Color.WHITE);
        startBtn.setBackground(greenBtnBg);
        startBtn.setAllCaps(false);
        startBtn.setOnClickListener(v -> activateIsland());
        actionCard.addView(startBtn);

        mainUI.addView(actionCard);

        // Build Overlays
        buildIslandAndStatusBar();
        buildControlCenter();

        // 4. iOS CUSTOMIZATION SLIDERS
        GradientDrawable cardBg2 = new GradientDrawable();
        cardBg2.setColor(Color.parseColor("#1C1C1E"));
        cardBg2.setCornerRadius(35f);

        LinearLayout customCard = new LinearLayout(this);
        customCard.setOrientation(LinearLayout.VERTICAL);
        customCard.setBackground(cardBg2);
        customCard.setPadding(35, 35, 35, 35);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = 35;

        TextView custHeader = new TextView(this);
        custHeader.setText("Notch Customization");
        custHeader.setTextColor(Color.WHITE);
        custHeader.setTextSize(18f);
        custHeader.setTypeface(null, Typeface.BOLD);
        customCard.addView(custHeader);

        String[] labels = {"Width", "Height", "Top Position (Y)", "Corner Roundness"};
        final String[] keys = {"w", "h", "y", "r"};
        int[] maxVals = {620, 150, 100, 100};
        int[] defVals = {280, 62, 8, 55}; // Optimized for Oppo F1s 720p

        for (int i = 0; i < 4; i++) {
            final int idx = i;
            TextView lbl = new TextView(this);
            lbl.setText(labels[i]);
            lbl.setTextColor(Color.parseColor("#AEAEB2"));
            lbl.setPadding(0, 28, 0, 8);
            customCard.addView(lbl);

            SeekBar sb = new SeekBar(this);
            sb.setMax(maxVals[i]);
            sb.setProgress(prefs.getInt(keys[i], defVals[i]));
            sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar s, int p, boolean u) {
                    if (!u) return;
                    int val = Math.max(p, 5);
                    prefs.edit().putInt(keys[idx], val).apply();
                    if (idx == 0) pillParams.width = val;
                    if (idx == 1) pillParams.height = val;
                    if (idx == 2) pillParams.topMargin = val;
                    if (idx == 3) pillBg.setCornerRadius((float) val);
                    islandPill.setLayoutParams(pillParams);
                }
                @Override public void onStartTrackingTouch(SeekBar s) {}
                @Override public void onStopTrackingTouch(SeekBar s) {}
            });
            customCard.addView(sb);
        }
        mainUI.addView(customCard, cardLp);
    }

    private void buildIslandAndStatusBar() {
        statusBarOverlay = new FrameLayout(getApplicationContext());
        statusBarOverlay.setBackgroundColor(Color.parseColor("#38000000"));

        islandPill = new FrameLayout(getApplicationContext());
        pillBg = new GradientDrawable();
        pillBg.setColor(Color.BLACK);
        pillBg.setStroke(2, Color.parseColor("#3A3A3C"));
        pillBg.setCornerRadius(prefs.getInt("r", 55));
        islandPill.setBackground(pillBg);
        islandPill.setPadding(24, 8, 24, 8);

        LinearLayout pillContent = new LinearLayout(getApplicationContext());
        pillContent.setOrientation(LinearLayout.VERTICAL);
        pillContent.setGravity(Gravity.CENTER);

        LinearLayout topIslandRow = new LinearLayout(getApplicationContext());
        topIslandRow.setOrientation(LinearLayout.HORIZONTAL);
        topIslandRow.setGravity(Gravity.CENTER);

        View liveDot = new View(getApplicationContext());
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setColor(Color.parseColor("#30D158"));
        dotBg.setCornerRadius(20f);
        liveDot.setBackground(dotBg);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(14, 14);
        dotLp.rightMargin = 14;
        topIslandRow.addView(liveDot, dotLp);

        islandText = new TextView(getApplicationContext());
        islandText.setText("iPhone • Ready");
        islandText.setTextColor(Color.WHITE);
        islandText.setTextSize(11f);
        islandText.setTypeface(null, Typeface.BOLD);
        topIslandRow.addView(islandText);

        musicRow = new LinearLayout(getApplicationContext());
        musicRow.setOrientation(LinearLayout.HORIZONTAL);
        musicRow.setGravity(Gravity.CENTER);
        musicRow.setVisibility(View.GONE);
        musicRow.setPadding(0, 10, 0, 0);

        final AudioManager audioMgr = (AudioManager) getSystemService(AUDIO_SERVICE);
        String[] mediaBtns = {"⏮", "⏯", "⏭"};
        final int[] keyCodes = {
                KeyEvent.KEYCODE_MEDIA_PREVIOUS,
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                KeyEvent.KEYCODE_MEDIA_NEXT
        };
        for (int i = 0; i < 3; i++) {
            final int code = keyCodes[i];
            Button mBtn = new Button(getApplicationContext());
            mBtn.setText(mediaBtns[i]);
            mBtn.setTextColor(Color.WHITE);
            mBtn.setTextSize(15f);
            mBtn.setBackgroundColor(Color.TRANSPARENT);
            mBtn.setOnClickListener(v -> {
                audioMgr.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, code));
                audioMgr.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, code));
            });
            musicRow.addView(mBtn);
        }

        pillContent.addView(topIslandRow);
        pillContent.addView(musicRow);
        islandPill.addView(pillContent);

        pillParams = new FrameLayout.LayoutParams(
                prefs.getInt("w", 280), prefs.getInt("h", 62));
        pillParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
