package com.xone.moneygame;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

public class MainActivity extends Activity {

    int coins = 0;
    LinearLayout layout;

    TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        t.setPadding(12, 18, 12, 18);
        return t;
    }

    Button button(String name) {
        Button b = new Button(this);
        b.setText(name);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
            Color.rgb(100, 50, 220)));
        return b;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(24, 24, 24, 24);
        layout.setBackgroundColor(Color.rgb(13, 10, 25));

        TextView title = text("XONE MONEY GAME", 26);
        title.setTypeface(null, Typeface.BOLD);
        layout.addView(title);

        TextView balance = text("SALDO COIN: " + coins, 22);
        layout.addView(balance);

        TextView rupiah = text("NILAI: Rp0", 18);
        layout.addView(rupiah);

        Button game = button("🎮 MAIN GAME");
        layout.addView(game);

        Button ads = button("▶ TONTON IKLAN");
        layout.addView(ads);

        Button wallet = button("💰 DOMPET DANA");
        layout.addView(wallet);

        Button withdraw = button("TARIK SALDO");
        layout.addView(withdraw);

        ads.setOnClickListener(v -> {
            coins += 100;
            balance.setText("SALDO COIN: " + coins);
            rupiah.setText("NILAI: Rp" + (coins / 10));
        });

        game.setOnClickListener(v -> {
            coins += 10;
            balance.setText("SALDO COIN: " + coins);
            rupiah.setText("NILAI: Rp" + (coins / 10));
        });

        wallet.setOnClickListener(v ->
            new android.app.AlertDialog.Builder(this)
                .setTitle("Dompet DANA")
                .setMessage("Fitur pengaturan DANA akan dibuat.")
                .setPositiveButton("OK", null).show()
        );

        withdraw.setOnClickListener(v ->
            new android.app.AlertDialog.Builder(this)
                .setTitle("Penarikan")
                .setMessage("Minimal penarikan 100.000 coin = Rp10.000.")
                .setPositiveButton("OK", null).show()
        );

        setContentView(layout);
    }
}
