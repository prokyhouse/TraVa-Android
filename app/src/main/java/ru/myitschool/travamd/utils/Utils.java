package ru.myitschool.travamd.utils;

import android.content.res.Resources;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import org.json.JSONObject;

import ru.myitschool.travamd.R;

public class Utils {
    public static String optionalText(JSONObject json, String field, String fallback) {
        return json.isNull(field) ? fallback : json.optString(field, fallback);
    }

    public static String formatYear(Resources resources, String year) {
        if (year == null || year.isEmpty() || "null".equals(year)) {
            return resources.getString(R.string.catalog_unavailable);
        }
        return resources.getString(R.string.catalog_year, year);
    }

    public static void replaceFragment(final FragmentManager manager, final Fragment fragment) {
        manager
                .beginTransaction()
                .replace(R.id.frame_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}
