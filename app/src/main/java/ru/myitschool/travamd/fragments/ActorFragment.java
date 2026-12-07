package ru.myitschool.travamd.fragments;

import android.annotation.SuppressLint;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.os.ConfigurationCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;

import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.math.BigDecimal;
import java.net.URL;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import ru.myitschool.travamd.R;
import ru.myitschool.travamd.utils.Constants;
import ru.myitschool.travamd.utils.Networking;
import ru.myitschool.travamd.utils.Utils;


public class ActorFragment extends Fragment {

    ImageView Poster;
    TextView Name, Birtday, PlaceOfBirth, Popularity;
    CollapsingToolbarLayout NameHeader;

    private String id = "";
    private String poster = "";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_actor,
                container,
                false);

        Name = v.findViewById(R.id.actor_name_l);
        Birtday = v.findViewById(R.id.actor_birtday);
        PlaceOfBirth = v.findViewById(R.id.actor_place_of_birth);
        Popularity = v.findViewById(R.id.actor_popularity);
        NameHeader = v.findViewById(R.id.collapsing);
        Poster = v.findViewById(R.id.actor_cover_l);
        //Получение данных из предыдущего фрагмента.
        Bundle bundle = getArguments();

        String unavailable = getString(R.string.catalog_unavailable);
        String name = unavailable;
        Birtday.setText(unavailable);
        PlaceOfBirth.setText(unavailable);
        Popularity.setText(unavailable);
        if (bundle != null) {
            id = bundle.getString("ID");
            name = bundle.getString("Name", unavailable);
            poster = bundle.getString("ProfilePath");
            Log.d("ID", id);
        }
        Name.setText(name);
        NameHeader.setTitle(name);

        Picasso.get()
                .load(Constants.COVER_W780_URL + poster)
                .into(Poster);

        //Получение дополнительных данных, помимо имени и фотографии Актера.
        ActorQueryTask actorAsync = new ActorQueryTask();
        actorAsync.execute(Networking.buildUrl(getResources(), Constants.ACTOR_URL + id));

        return v;
    }


    @SuppressLint("StaticFieldLeak")
    private class ActorQueryTask extends AsyncTask<URL, Void, JSONObject> {
        private final Lifecycle requestLifecycle = getViewLifecycleOwner().getLifecycle();

        @Override
        protected JSONObject doInBackground(URL... urls) {
            try {
                return new JSONObject(Networking.getJson(urls[0]));
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(JSONObject actor) {
            if (requestLifecycle.getCurrentState() == Lifecycle.State.DESTROYED || actor == null) return;

            String unavailable = getString(R.string.catalog_unavailable);
            Locale locale = ConfigurationCompat.getLocales(getResources().getConfiguration()).get(0);
            String name = Utils.optionalText(actor, "name", unavailable);
            Name.setText(name);
            NameHeader.setTitle(name);
            PlaceOfBirth.setText(Utils.optionalText(actor, "place_of_birth", unavailable));
            Birtday.setText(formatBirthday(Utils.optionalText(actor, "birthday", ""), locale, unavailable));
            Popularity.setText(formatPopularity(Utils.optionalText(actor, "popularity", ""), locale, unavailable));
        }
    }

    private static String formatBirthday(String value, Locale locale, String fallback) {
        SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        input.setLenient(false);
        ParsePosition position = new ParsePosition(0);
        Date date = input.parse(value, position);
        if (date == null || position.getIndex() != value.length()) return fallback;
        return DateFormat.getDateInstance(DateFormat.MEDIUM, locale).format(date);
    }

    private static String formatPopularity(String value, Locale locale, String fallback) {
        try {
            BigDecimal number = new BigDecimal(value);
            NumberFormat format = NumberFormat.getNumberInstance(locale);
            format.setMaximumFractionDigits(Math.max(number.scale(), 0));
            return format.format(number);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
