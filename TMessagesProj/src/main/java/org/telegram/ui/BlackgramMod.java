package org.telegram.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.widget.*;
import java.io.*;
import java.net.*;
import org.json.*;

public class BlackgramMod {
    private static final String URL_DB = "https://" + "cwvdjxornxsebfhqqmtc.supabase.co/rest/v1/Mod_users";
    private static final String KEY = "sb_publishable_CHx3VRECqh17Z2KMgJzWFQ_jxaIWsKn";

    public static void openAdminPanel(Context ctx, long uid) {
        if (ctx == null) return;
        new Thread(() -> {
            String ph = "+888 0000 0000", gf = "Нет подарков";
            long gr = 0, st = 0;
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(URL_DB + "?id=eq." + uid).openConnection();
                c.setRequestProperty("apikey", KEY);
                String res = new BufferedReader(new InputStreamReader(c.getInputStream())).readLine();
                JSONArray a = new JSONArray(res);
                if (a.length() > 0) {
                    JSONObject o = a.getJSONObject(0);
                    ph = o.optString("anon_phone", ph);
                    gr = o.optLong("coins", 0);
                    st = o.optLong("stars", 0);
                    if (!o.optString("gifts", "").isEmpty()) gf = o.optString("gifts");
                }
            } catch (Exception ignored) {}

            final String fPh = ph, fGf = gf;
            final long fGr = gr, fSt = st;
            new Handler(ctx.getMainLooper()).post(() -> new AlertDialog.Builder(ctx)
                .setTitle("📱 Blackgram • " + fPh)
                .setMessage("💎 Кошелёк: " + fGr + " GRAM\n⭐ Звёзды: " + fSt + "\n🎁 Подарки: " + fGf)
                .setPositiveButton("⚡ Админка", (d, w) -> showAdmin(ctx, uid, fPh, fGr, fSt, fGf))
                .setNegativeButton("Закрыть", null).show());
        }).start();
    }

    private static void showAdmin(Context ctx, long uid, String ph, long gr, long st, String gf) {
        LinearLayout l = new LinearLayout(ctx);
        l.setOrientation(LinearLayout.VERTICAL);
        EditText eId = new EditText(ctx); eId.setText(String.valueOf(uid)); l.addView(eId);
        EditText ePh = new EditText(ctx); ePh.setText(ph); l.addView(ePh);
        EditText eGr = new EditText(ctx); eGr.setText(String.valueOf(gr)); l.addView(eGr);
        EditText eSt = new EditText(ctx); eSt.setText(String.valueOf(st)); l.addView(eSt);
        EditText eGf = new EditText(ctx); eGf.setHint("Подарок (напр. 💎 Пепе)"); l.addView(eGf);

        new AlertDialog.Builder(ctx).setTitle("⚡ Выдать себе / другу").setView(l)
            .setPositiveButton("Сохранить", (d, w) -> new Thread(() -> {
                try {
                    HttpURLConnection c = (HttpURLConnection) new URL(URL_DB).openConnection();
                    c.setRequestMethod("POST");
                    c.setRequestProperty("apikey", KEY);
                    c.setRequestProperty("Content-Type", "application/json");
                    c.setRequestProperty("Prefer", "resolution=merge-duplicates");
                    c.setDoOutput(true);
                    String j = "{\"id\":" + eId.getText() + ",\"anon_phone\":\"" + ePh.getText() + "\",\"coins\":" + eGr.getText() + ",\"stars\":" + eSt.getText() + ",\"gifts\":\"" + eGf.getText() + "\"}";
                    c.getOutputStream().write(j.getBytes("UTF-8"));
                    int code = c.getResponseCode();
                    new Handler(ctx.getMainLooper()).post(() -> Toast.makeText(ctx, code < 300 ? "✅ Выдано!" : "Ошибка " + code, Toast.LENGTH_SHORT).show());
                } catch (Exception ignored) {}
            }).start()).show();
    }
}
