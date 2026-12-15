package org.telegram.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class BlackgramMod
      private static final String SUPABASE_URL = "https://" + "cwvdjxornxsebfhqqmtc.supabase.co/rest/v1/Mod_users";

    private static final String API_KEY = "sb_publishable_CHx3VRECqh17Z2KMgJzWFQ_jxaIWsKn";

    public static void openAdminPanel(Context context, long myTgId) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText targetIdInput = new EditText(context);
        targetIdInput.setHint("ID пользователя");
        targetIdInput.setText(String.valueOf(myTgId));
        layout.addView(targetIdInput);

        final EditText phoneInput = new EditText(context);
        phoneInput.setHint("Номер +888 0000 0000");
        layout.addView(phoneInput);

        final EditText coinsInput = new EditText(context);
        coinsInput.setHint("Баланс монет");
        layout.addView(coinsInput);

        final EditText starsInput = new EditText(context);
        starsInput.setHint("Баланс звёзд");
        layout.addView(starsInput);

        final EditText giftInput = new EditText(context);
        giftInput.setHint("Подарок (напр. 💎 Пепе)");
        layout.addView(giftInput);

        new AlertDialog.Builder(context)
            .setTitle("⚡ Blackgram Admin")
            .setView(layout)
            .setPositiveButton("Выдать", (dialog, which) -> {
                long uid = myTgId;
                try { uid = Long.parseLong(targetIdInput.getText().toString().trim()); } catch (Exception ignored) {}
                saveToCloud(context, uid, phoneInput.getText().toString().trim(),
                        parseLongSafe(coinsInput.getText().toString()),
                        parseLongSafe(starsInput.getText().toString()),
                        giftInput.getText().toString().trim());
            })
            .setNegativeButton("Отмена", null)
            .show();
    }

    private static long parseLongSafe(String s) {
        try { return Long.parseLong(s.trim()); } catch (Exception e) { return 0; }
    }

    private static void saveToCloud(Context ctx, long id, String phone, long coins, long stars, String gift) {
        new Thread(() -> {
            try {
                URL url = new URL(SUPABASE_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("apikey", API_KEY);
                conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Prefer", "resolution=merge-duplicates");
                conn.setDoOutput(true);

                String json = "{\"id\":" + id +
                        ",\"anon_phone\":\"" + (phone.isEmpty() ? "+888 8888 8888" : phone) + "\"" +
                        ",\"coins\":" + coins +
                        ",\"stars\":" + stars +
                        ",\"gifts\":\"" + gift + "\"}";

                try (OutputStream os = conn.getOutputStream()) { os.write(json.getBytes("UTF-8")); }
                int code = conn.getResponseCode();
                new android.os.Handler(ctx.getMainLooper()).post(() -> Toast.makeText(ctx,
                        (code >= 200 && code < 300) ? "✅ Выдано в облако!" : "Ошибка: " + code,
                        Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                new android.os.Handler(ctx.getMainLooper()).post(() -> Toast.makeText(ctx, "Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}
