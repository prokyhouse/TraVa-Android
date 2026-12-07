package ru.myitschool.travamd.utils;

import android.content.res.Resources;
import android.net.Uri;
import android.text.TextUtils;

import androidx.core.os.ConfigurationCompat;
import androidx.core.os.LocaleListCompat;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Locale;
import java.util.Scanner;

import ru.myitschool.travamd.R;

public class Networking {

    public static URL buildUrl(Resources resources, String queryUrl) {
        return buildUrl(resources, queryUrl, null);
    }

    public static URL buildUrl(Resources resources, String queryUrl, String page) {
        Uri.Builder builder = Uri.parse(queryUrl).buildUpon()
                .appendQueryParameter("api_key", Constants.API_KEY)
                .appendQueryParameter("language", catalogLanguage(resources));
        if (!TextUtils.isEmpty(page)) {
            builder.appendQueryParameter("page", page);
        }
        builder.appendQueryParameter("region", "US");
        Uri uri = builder.build();

        URL url = null;
        try {
            url = new URL(uri.toString());
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }

        return url;
    }

    private static String catalogLanguage(Resources resources) {
        String fallbackTag = resources.getString(R.string.catalog_language_tag);
        String language = Locale.forLanguageTag(fallbackTag).getLanguage();
        LocaleListCompat locales = ConfigurationCompat.getLocales(resources.getConfiguration());
        for (int index = 0; index < locales.size(); index++) {
            Locale locale = locales.get(index);
            if (locale != null && language.equals(locale.getLanguage())) {
                return locale.getCountry().isEmpty() ? fallbackTag : language + "-" + locale.getCountry();
            }
        }
        return fallbackTag;
    }

    public static String getJson(URL url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        try {
            InputStream inputStream = connection.getInputStream();

            Scanner scanner = new Scanner(inputStream);

            scanner.useDelimiter("\\A");

            if (scanner.hasNext()) {
                return scanner.next();
            } else {
                return null;
            }

        } finally {
            connection.disconnect();
            connection.connect();
        }

    }

}
