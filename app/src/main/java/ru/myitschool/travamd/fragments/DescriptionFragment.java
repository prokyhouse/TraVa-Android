package ru.myitschool.travamd.fragments;

import android.annotation.SuppressLint;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;

import ru.myitschool.travamd.R;
import ru.myitschool.travamd.adapters.ActorAdapter;
import ru.myitschool.travamd.adapters.MovieAdapter;
import ru.myitschool.travamd.callbacks.OnChangeFragmentListener;
import ru.myitschool.travamd.models.Actor;
import ru.myitschool.travamd.models.Movie;
import ru.myitschool.travamd.utils.Constants;
import ru.myitschool.travamd.utils.Networking;
import ru.myitschool.travamd.utils.Utils;

public class DescriptionFragment extends Fragment {

    ImageView movieImagePoster, movieImageBackPoster;
    TextView movieOriginalTitle, movieTitle, movieReleaseDate,
            movieOverview, movieGenres, movieAverage, movieRating;
    CardView cardOverview;


    RecyclerView.LayoutManager layoutManagerActor, layoutManagerRecommendation;
    private RecyclerView recyclerViewActor;
    private MovieAdapter mMovieAdapter;
    private final ArrayList<Movie> movieList = new ArrayList<>();
    private final ArrayList<Actor> actorList = new ArrayList<>();


    long movieID = 0;
    private boolean series;

    String jsonResult = "";
    String coverPath = "";
    String actorProfilePath = "";
    String actorID = "";

    public static DescriptionFragment newInstance(Movie movie) {
        DescriptionFragment fragment = new DescriptionFragment();

        //Передача имеющихся данных между фрагментами для сохранения трафика
        Bundle bundle = new Bundle();
        bundle.putLong("id", movie.getMovieId());
        bundle.putBoolean("series", movie.isSeries());
        bundle.putString("cover_path", movie.getCover_url());
        bundle.putString("name", movie.getMovieName());
        bundle.putString("nameOriginal", movie.getMovieNameOriginal());
        bundle.putString("overview", movie.getMovieOverview());
        bundle.putString("release_year", movie.getMovieYear());

        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_description, container, false);

        int CardType = 3;

        Bundle bundle = getArguments();

        androidx.appcompat.widget.Toolbar toolbar = getActivity().findViewById(R.id.toolbar);


        String unavailable = getString(R.string.catalog_unavailable);
        String name = unavailable;
        String nameOriginal = unavailable;
        String overview = unavailable;
        String releaseDate = unavailable;
        if (bundle != null) {
            movieID = bundle.getLong("id");
            series = bundle.getBoolean("series");
            coverPath = bundle.getString("cover_path");
            name = bundle.getString("name", unavailable);
            nameOriginal = bundle.getString("nameOriginal", unavailable);
            if (bundle.containsKey("release_year")) {
                releaseDate = Utils.formatYear(getResources(), bundle.getString("release_year"));
            } else {
                // Older fragment arguments already contain the year label.
                String oldLabel = bundle.getString("year", "");
                String rawYear = oldLabel.substring(oldLabel.indexOf(':') + 1).trim();
                releaseDate = Utils.formatYear(getResources(), rawYear);
            }
            overview = bundle.getString("overview", unavailable);

            toolbar.setSubtitle(name);
        }

        //Основные поля фрагмента.
        movieImagePoster = v.findViewById(R.id.image_movie_detail_poster);
        movieImageBackPoster = v.findViewById(R.id.backdrop_image);
        movieOriginalTitle = v.findViewById(R.id.text_movie_original_title);
        movieTitle = v.findViewById(R.id.text_movie_title);
        movieReleaseDate = v.findViewById(R.id.text_movie_release_date);
        movieOverview = v.findViewById(R.id.text_movie_overview);
        movieGenres = v.findViewById(R.id.text_movie_genre);
        movieAverage = v.findViewById(R.id.text_movie_smth);

        ProgressBar progressBarActor = v.findViewById(R.id.progress_bar_actor);
        ProgressBar progressBarRecommendation = v.findViewById(R.id.progress_bar_recommendation);

        movieRating = v.findViewById(R.id.text_movie_rating);

        cardOverview = v.findViewById(R.id.card_movie_overview);

        recyclerViewActor = v.findViewById(R.id.recycler_view_actor);
        RecyclerView recyclerViewRecommendation = v.findViewById(R.id.recycler_view_recommendation);

        ActorAdapter actorAdapter = new ActorAdapter(actorList, mChangeFragmentListener);
        mMovieAdapter = new MovieAdapter(movieList, CardType, mChangeFragmentListener);

        recyclerViewActor.setHasFixedSize(true);
        recyclerViewRecommendation.setHasFixedSize(true);

        layoutManagerActor = new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);
        layoutManagerRecommendation = new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);

        recyclerViewActor.setLayoutManager(layoutManagerActor);
        recyclerViewRecommendation.setLayoutManager(layoutManagerRecommendation);

        recyclerViewRecommendation.setAdapter(mMovieAdapter);
        recyclerViewActor.setAdapter(actorAdapter);


        //Получение детальных данных о выбранном фильме.
        DescriptionFragment.MovieQueryTask movieAsync = new MovieQueryTask(v);
        //Получение данных об актерах.
        DescriptionFragment.ActorQueryTask actorAsync = new ActorQueryTask(v);
        //Получение данных рекомендуемых фильмов.
        DescriptionFragment.MovieRecQueryTask movieRecAsync = new MovieRecQueryTask(v);

        //Все необходимые URL находятся в классе Constants.
        String detailsUrl = (series ? Constants.TV_URL : Constants.BASE_URL) + movieID;
        movieAsync.execute(Networking.buildUrl(getResources(), detailsUrl));
        actorAsync.execute(Networking.buildUrl(getResources(), detailsUrl + "/credits"));
        movieRecAsync.execute(Networking.buildUrl(getResources(), detailsUrl + "/recommendations"));

        //Заполнение полей.
        Glide.with(getContext())
                .load(Constants.COVER_W780_URL + coverPath)
                .crossFade()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(movieImagePoster);


        movieTitle.setText(name);
        movieOriginalTitle.setText(nameOriginal);

        movieReleaseDate.setText(releaseDate);

        //Если поле не содержит информации, оно скрывается.
        showOverview(overview);

        return v;
    }


    private void showOverview(String overview) {
        cardOverview.setVisibility(overview.isEmpty() ? View.GONE : View.VISIBLE);
        movieOverview.setText(overview);
    }

    @SuppressLint("StaticFieldLeak")
    private class MovieQueryTask extends AsyncTask<URL, Movie, Void> {
        private final View targetView;

        MovieQueryTask(View targetView) {
            this.targetView = targetView;
        }


        String backdrop_path, vote_average;
        String localizedTitle, localizedOriginalTitle, localizedOverview;
        JSONArray genresArray;
        String genres = "";

        @Override
        protected void onPreExecute() {

        }

        @Override
        protected Void doInBackground(URL... urls) {

            URL url = urls[0];
            String jsonResult = "";

            try {
                jsonResult = Networking.getJson(url);
                JSONObject json = new JSONObject(jsonResult);
                String titleKey = series ? "name" : "title";
                String originalKey = series ? "original_name" : "original_title";
                localizedTitle = Utils.optionalText(json, titleKey, null);
                localizedOriginalTitle = Utils.optionalText(json, originalKey, null);
                localizedOverview = Utils.optionalText(json, "overview", null);
                backdrop_path = json.getString("backdrop_path");
                vote_average = Utils.optionalText(json, "vote_average", null);
                genresArray = json.getJSONArray("genres");

                for (int i = 0; i < genresArray.length(); i++) {
                    genres = genres + genresArray.getJSONObject(i).getString("name") + "\n";
                }

            } catch (IOException e) {
                e.printStackTrace();
                genres = null;

            } catch (JSONException e) {
                e.printStackTrace();
            }

            return null;
        }

        @Override
        protected void onProgressUpdate(Movie... values) {

        }

        @Override
        protected void onPostExecute(Void aVoid) {

            if (getView() != targetView) return;
            if (localizedTitle != null && !localizedTitle.isEmpty()) {
                movieTitle.setText(localizedTitle);
                if (isVisible()) {
                    androidx.appcompat.widget.Toolbar toolbar = requireActivity().findViewById(R.id.toolbar);
                    toolbar.setSubtitle(localizedTitle);
                }
            }
            if (localizedOriginalTitle != null) movieOriginalTitle.setText(localizedOriginalTitle);
            if (localizedOverview != null) showOverview(localizedOverview);

            //Если в JSON не содержалось информации о задней картинке, она заменяется постером.
            try {
                if (backdrop_path.equals("null")) {
                    backdrop_path = coverPath;
                }

                Picasso.get()
                        .load(Constants.COVER_W780_URL + backdrop_path)
                        .error(R.drawable.cover_back)
                        .into(movieImageBackPoster);
            } catch (Exception e) {
                e.printStackTrace();
            }
            //Заполнение полей.
            movieGenres.setText(genres == null || genres.isEmpty() ? getString(R.string.catalog_unavailable) : genres);
            String rating = vote_average == null ? getString(R.string.catalog_not_rated) : vote_average;
            movieAverage.setText(rating);
            movieRating.setText(rating);

        }

    }

    @SuppressLint("StaticFieldLeak")
    private class ActorQueryTask extends AsyncTask<URL, Actor, Void> {
        private final View targetView;

        ActorQueryTask(View targetView) {
            this.targetView = targetView;
        }


        @Override
        protected void onPreExecute() {

        }

        @Override
        protected Void doInBackground(URL... urls) {

            URL url = urls[0];


            try {

                jsonResult = Networking.getJson(url);
                JSONObject json = new JSONObject(jsonResult);
                JSONArray items = json.getJSONArray("cast");

                for (int i = 0; i < items.length() - 1; i++) {
                    String actorName = items.getJSONObject(i).getString("name");
                    actorProfilePath = items.getJSONObject(i).getString("profile_path");
                    String actorCharacter = items.getJSONObject(i).getString("character");
                    actorID = items.getJSONObject(i).getString("id");

                    Actor actorQueried = new Actor(actorID, actorName, actorCharacter, actorProfilePath);
                    publishProgress(actorQueried);
                }
            } catch (Exception e) {
                e.printStackTrace();

            }


            return null;
        }

        @Override
        protected void onProgressUpdate(Actor... values) {

            if (getView() != targetView) return;
            actorList.add(values[0]);
            recyclerViewActor.getAdapter().notifyDataSetChanged();

        }

        @Override
        protected void onPostExecute(Void aVoid) {

        }

    }

    private class MovieRecQueryTask extends AsyncTask<URL, Movie, Void> {
        private final View targetView;

        MovieRecQueryTask(View targetView) {
            this.targetView = targetView;
        }


        @Override
        protected void onPreExecute() {

        }

        @Override
        protected Void doInBackground(URL... urls) {

            URL url = urls[0];
            String coverImage, movieName, movieNameOriginal, movieYear, movieOverview;
            String jsonResult;
            long movieId;
            try {
                jsonResult = Networking.getJson(url);
                JSONObject json = new JSONObject(jsonResult);
                JSONArray resultArray = json.getJSONArray("results");

                for (int i = 0; i < resultArray.length(); i++) {
                    JSONObject movie = resultArray.getJSONObject(i);
                    coverImage = movie.getString("poster_path");
                    movieName = movie.getString(series ? "name" : "title");
                    movieNameOriginal = movie.getString(series ? "original_name" : "original_title");
                    movieYear = movie.getString(series ? "first_air_date" : "release_date").split("-")[0];
                    movieId = movie.getLong("id");
                    movieOverview = movie.getString("overview");

                    Movie movieQueried = new Movie(coverImage, movieName, movieNameOriginal, movieYear, movieId, movieOverview, series);
                    publishProgress(movieQueried);
                }

            } catch (IOException | JSONException e) {
                e.printStackTrace();

            }
            return null;
        }

        @Override
        protected void onProgressUpdate(Movie... values) {
            if (getView() != targetView) return;
            movieList.add(values[0]);
            mMovieAdapter.notifyDataSetChanged();
        }

        @Override
        protected void onPostExecute(Void aVoid) {

        }
    }

    private final OnChangeFragmentListener mChangeFragmentListener = fragment -> Utils.replaceFragment(
            getActivity().getSupportFragmentManager(),
            fragment
    );

}