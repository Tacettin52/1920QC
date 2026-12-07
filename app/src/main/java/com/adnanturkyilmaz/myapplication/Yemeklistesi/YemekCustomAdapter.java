package com.adnanturkyilmaz.myapplication.Yemeklistesi;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.adnanturkyilmaz.myapplication.R;

import java.util.List;

public class YemekCustomAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final List<String> listTarih;
    private final List<String> listGunduz;
    private final List<String> listAksam;

    public YemekCustomAdapter(Context context, List<String> listTarih, List<String> listGunduz, List<String> listAksam) {
        this.inflater = LayoutInflater.from(context);
        this.listTarih = listTarih;
        this.listGunduz = listGunduz;
        this.listAksam = listAksam;
    }

    @Override
    public int getCount() {
        return listTarih.size();
    }

    @Override
    public Object getItem(int position) {
        return listTarih.get(position);
    }

    @Override
    public long getItemId(int pos) {
        return pos;
    }

    @Override
    public View getView(int i, View view, ViewGroup parent) {
        // Satır görünümü tekrar kullanılıyor; satır için ayrı row_yemek düzeni şişiriliyor.
        if (view == null) {
            view = inflater.inflate(R.layout.row_yemek, parent, false);
        }
        ((TextView) view.findViewById(R.id.tv_row_tarih)).setText(listTarih.get(i));
        ((TextView) view.findViewById(R.id.tv_row_gunduz)).setText(listGunduz.get(i));
        ((TextView) view.findViewById(R.id.tv_row_aksam)).setText(listAksam.get(i));
        return view;
    }
}
