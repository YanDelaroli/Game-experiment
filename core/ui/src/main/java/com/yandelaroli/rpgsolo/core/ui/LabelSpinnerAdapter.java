package com.yandelaroli.rpgsolo.core.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public final class LabelSpinnerAdapter<T> extends ArrayAdapter<T> {
    public LabelSpinnerAdapter(Context context, List<T> values) {
        super(context, android.R.layout.simple_spinner_item, values);
        setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        TextView view = (TextView) super.getView(position, convertView, parent);
        style(view, UiKit.COLOR_TEXT, UiKit.COLOR_SURFACE_ALT);
        return view;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        TextView view = (TextView) super.getDropDownView(position, convertView, parent);
        style(view, UiKit.COLOR_TEXT, UiKit.COLOR_SURFACE);
        return view;
    }

    private void style(TextView view, int textColor, int backgroundColor) {
        view.setTextColor(textColor);
        view.setTextSize(15);
        view.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
        view.setBackgroundColor(backgroundColor);
        int padding = UiKit.dp(getContext(), 12);
        view.setPadding(padding, padding, padding, padding);
    }
}
