package com.adnanturkyilmaz.myapplication.Yemeklistesi;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.adnanturkyilmaz.myapplication.BuildConfig;
import com.adnanturkyilmaz.myapplication.R;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Calendar;

public class YemekActivity extends AppCompatActivity {

    private static final String TAG = "YemekActivity";
    private static final String SHEET_ID = "1oEAlNSeJj0vcF41mXg14LmkwrRCFxXL-m31dPPU75RI";
    private static final String SHEET_NAME = "Form Yanıtları 1";
    /** Tabloda her gün için ayrılmış satır sayısı (1. gün: 1-6. satırlar, 2. gün: 7-12. satırlar ...). */
    private static final int GUN_BASINA_SATIR = 6;

    private final ArrayList<String> listTarih = new ArrayList<>();
    private final ArrayList<String> listGunduz = new ArrayList<>();
    private final ArrayList<String> listAksam = new ArrayList<>();

    private ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_yemek);
        listView = findViewById(R.id.listview_id);
        menuyuGetir();
    }

    private void menuyuGetir() {
        // API anahtarı artık koda yazılmıyor; local.properties içindeki SHEETS_API_KEY'den geliyor.
        String apiKey = BuildConfig.SHEETS_API_KEY;
        if (apiKey == null || apiKey.isEmpty()) {
            toast("Yemek listesi için API anahtarı tanımlı değil.");
            return;
        }
        String url = "https://sheets.googleapis.com/v4/spreadsheets/" + SHEET_ID
                + "/values/" + Uri.encode(SHEET_NAME) + "?key=" + apiKey;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    JSONArray satirlar = response.optJSONArray("values");
                    if (satirlar == null) {
                        toast("Yemek listesi boş.");
                        return;
                    }
                    bugununSatirlariniEkle(satirlar);
                    if (listTarih.isEmpty()) {
                        toast("Bugün için menü bulunamadı.");
                    }
                    // Adaptör bir kez kuruluyor (önceden her satırda yeniden oluşturuluyordu).
                    listView.setAdapter(new YemekCustomAdapter(this, listTarih, listGunduz, listAksam));
                },
                error -> {
                    Log.e(TAG, "Yemek listesi alınamadı", error);
                    toast(error instanceof NoConnectionError
                            ? "İnternet bağlantısı yok."
                            : "Yemek listesi alınamadı.");
                });
        request.setRetryPolicy(new DefaultRetryPolicy(15000, 0, 1f));
        Volley.newRequestQueue(this).add(request);
    }

    /** Ayın gününe göre tablodaki ilgili 6 satırı listeye ekler (0. satır başlık). */
    private void bugununSatirlariniEkle(JSONArray satirlar) {
        int gun = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
        int ilk = (gun - 1) * GUN_BASINA_SATIR + 1;
        int son = Math.min(ilk + GUN_BASINA_SATIR, satirlar.length());
        for (int i = ilk; i < son; i++) {
            JSONArray satir = satirlar.optJSONArray(i);
            if (satir == null) continue;
            // Boş hücreler Sheets API'de hiç gelmez; optString ile eksik sütunlar boş kalır.
            listTarih.add(satir.optString(0, ""));
            listGunduz.add(satir.optString(1, ""));
            listAksam.add(satir.optString(2, ""));
        }
    }

    private void toast(String mesaj) {
        Toast.makeText(this, mesaj, Toast.LENGTH_SHORT).show();
    }
}
