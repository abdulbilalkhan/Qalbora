package com.meriibadat.Constants;

import android.content.Context;
import android.content.SharedPreferences;

public class AppPreferences {


    public void setPreferencesLong(Context context, String key, long value) {

        SharedPreferences.Editor editor = context.getSharedPreferences("MeriIbadaat", Context.MODE_PRIVATE).edit();
        editor.putLong(key, value);
        editor.commit();

    }

    public void setPreferences(Context context, String key, String value) {

        SharedPreferences.Editor editor = context.getSharedPreferences("MeriIbadaat", Context.MODE_PRIVATE).edit();
        editor.putString(key, value);
        editor.commit();

    }

    public void setPreferences1(Context context, String key, String value) {

        SharedPreferences.Editor editor = context.getSharedPreferences("MeriIbadaat", Context.MODE_PRIVATE).edit();
        editor.putString(key, value);
        editor.commit();

    }

    public long getPreferencesLong(Context context, String key) {

        SharedPreferences prefs = context.getSharedPreferences("MeriIbadaat", Context.MODE_PRIVATE);
        long value = prefs.getLong(key, 0);
        return value;
    }

    public String getPreferences(Context context, String key)
    {
        SharedPreferences prefs = context.getSharedPreferences("MeriIbadaat", Context.MODE_PRIVATE);
        String value = prefs.getString(key, "");
        return value;
    }

    public String getPreferences1(Context context, String key) {

        SharedPreferences prefs = context.getSharedPreferences("MeriIbadaat", Context.MODE_PRIVATE);
        String value = prefs.getString(key, "");
        return value;
    }

    public void clearSharedPreference(Context context)
    {
        SharedPreferences prefs;
        SharedPreferences.Editor editor;

        prefs = context.getSharedPreferences("MeriIbadaat", Context.MODE_PRIVATE);
        editor = prefs.edit();

        editor.clear();
        editor.commit();
    }



}
