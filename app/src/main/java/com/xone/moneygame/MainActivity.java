package com.xone.moneygame;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import android.content.SharedPreferences;
import android.text.InputType;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    int coins;
    String dana;
    SharedPreferences prefs;
    LinearLayout layout;
    TextView balance, rupiah;

    final int[] coinOptions = {
        100, 200, 500, 1000, 2500,
        5000, 10000, 25000, 50000, 100000
    };

    final int[] rupiahOptions = {
        400, 200, 800, 1500, 3000,
        5000, 8000, 15000, 25000, 40000
    };

    TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        t.setPadding(12, 14, 12, 14);
        return t;
    }

    Button button(String name) {
        Button b = new Button(this);
        b.setText(name);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(100, 50, 220)
            )
        );
        return b;
    }

    void save() {
        prefs.edit()
            .putInt("coins", coins)
            .putString("dana", dana)
            .apply();
    }

    void updateBalance() {
        balance.setText("SALDO COIN: " + coins);
        rupiah.setText("XONE MONEY GAME");
        save();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("xone_data", MODE_PRIVATE);
        coins = prefs.getInt("coins", 0);
        dana = prefs.getString("dana", "");

        ScrollView scroll = new ScrollView(this);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(24, 24, 24, 24);
        layout.setBackgroundColor(Color.rgb(13, 10, 25));

        TextView title = text("XONE MONEY GAME", 26);
        title.setTypeface(null, Typeface.BOLD);
        layout.addView(title);

        balance = text("", 22);
        layout.addView(balance);

        rupiah = text("", 15);
        layout.addView(rupiah);

        Button game = button("🎮 MAIN GAME (DEMO)");
        layout.addView(game);

        Button ads = button("▶ TONTON IKLAN");
        layout.addView(ads);

        Button wallet = button("💰 ATUR NOMOR DANA");
        layout.addView(wallet);

        Button withdraw = button("💸 TARIK SALDO");
        layout.addView(withdraw);

        Button history = button("📋 RIWAYAT PENARIKAN");
        layout.addView(history);

        TextView note = text(
            "Penarikan diproses manual oleh admin. " +
            "Versi ini masih penyimpanan lokal.",
            13
        );
        layout.addView(note);

        game.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Mode Demo")
                .setMessage("Ini hanya tes permainan. " +
                    "Coin demo belum memiliki nilai uang sungguhan.")
                .setPositiveButton("Dapatkan 10 coin demo", (d, w) -> {
                    coins += 10;
                    updateBalance();
                })
                .setNegativeButton("Batal", null)
                .show();
        });

        ads.setOnClickListener(v ->
            new AlertDialog.Builder(this)
                .setTitle("Iklan")
                .setMessage("Iklan asli belum terhubung. " +
                    "Coin tidak akan ditambahkan sebelum iklan " +
                    "resmi dan verifikasi reward dipasang.")
                .setPositiveButton("OK", null)
                .show()
        );

        wallet.setOnClickListener(v -> openDana());

        withdraw.setOnClickListener(v -> openWithdraw());

        history.setOnClickListener(v -> showHistory());

        scroll.addView(layout);
        setContentView(scroll);
        updateBalance();
    }

    void openDana() {
        EditText input = new EditText(this);
        input.setText(dana);
        input.setHint("Masukkan nomor DANA");
        input.setInputType(InputType.TYPE_CLASS_PHONE);

        new AlertDialog.Builder(this)
            .setTitle("Nomor DANA")
            .setView(input)
            .setPositiveButton("SIMPAN", (d, w) -> {
                String number = input.getText().toString().trim();

                if (number.length() < 8) {
                    Toast.makeText(this,
                        "Nomor DANA tidak valid",
                        Toast.LENGTH_SHORT).show();
                    return;
                }

                dana = number;
                save();

                Toast.makeText(this,
                    "Nomor DANA tersimpan",
                    Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("BATAL", null)
            .show();
    }

    void openWithdraw() {
        if (dana.isEmpty()) {
            Toast.makeText(this,
                "Simpan nomor DANA terlebih dahulu",
                Toast.LENGTH_LONG).show();
            openDana();
            return;
        }

        String[] options = new String[coinOptions.length];

        for (int i = 0; i < coinOptions.length; i++) {
            options[i] = coinOptions[i] + " coin = Rp" +
                String.format(Locale.US, "%,d", rupiahOptions[i]);
        }

        new AlertDialog.Builder(this)
            .setTitle("Pilih Nominal Penarikan")
            .setItems(options, (dialog, which) -> {
                int selectedCoins = coinOptions[which];
                int selectedRupiah = rupiahOptions[which];

                if (coins < selectedCoins) {
                    Toast.makeText(this,
                        "Coin kamu belum cukup",
                        Toast.LENGTH_SHORT).show();
                    return;
                }

                confirmWithdraw(selectedCoins, selectedRupiah);
            })
            .setNegativeButton("BATAL", null)
            .show();
    }

    void confirmWithdraw(int amount, int money) {
        new AlertDialog.Builder(this)
            .setTitle("Konfirmasi Penarikan")
            .setMessage(
                "Coin: " + amount +
                "\nUang: Rp" + money +
                "\nNomor DANA: " + dana +
                "\n\nKirim permintaan penarikan?"
            )
            .setPositiveButton("KIRIM", (d, w) -> {
                if (coins < amount) return;

                coins -= amount;

                String date = new SimpleDateFormat(
                    "dd-MM-yyyy HH:mm",
                    Locale.getDefault()
                ).format(new Date());

                String record = "MENUNGGU | " + date +
                    " | " + amount + " coin | Rp" + money +
                    " | DANA " + dana;

                String old = prefs.getString("history", "");
                String updated = record +
                    (old.isEmpty() ? "" : "\n" + old);

                prefs.edit()
                    .putString("history", updated)
                    .apply();

                updateBalance();

                new AlertDialog.Builder(this)
                    .setTitle("Permintaan Tersimpan")
                    .setMessage(
                        "Permintaan penarikan tersimpan di HP ini.\n\n" +
                        "Status: MENUNGGU\n" +
                        "Catatan: Admin belum menerima permintaan " +
                        "secara online dan belum melakukan pembayaran."
                    )
                    .setPositiveButton("OK", null)
                    .show();
            })
            .setNegativeButton("BATAL", null)
            .show();
    }

    void showHistory() {
        String records = prefs.getString(
            "history", "Belum ada penarikan."
        );

        new AlertDialog.Builder(this)
            .setTitle("Riwayat Penarikan")
            .setMessage(records.replace("\n", "\n\n"))
            .setPositiveButton("TUTUP", null)
            .show();
    }
}
