package ru.myitschool.travamd.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import ru.myitschool.travamd.R;
import ru.myitschool.travamd.fragments.MainFragment;
import ru.myitschool.travamd.fragments.PopularFragment;
import ru.myitschool.travamd.fragments.SeriesFragment;
import ru.myitschool.travamd.fragments.UpcomingFragment;

/**
 * Created by Kirill Prokofyev on 19.06.21.
 */

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FragmentManager fragments = getSupportFragmentManager();
        if (savedInstanceState == null) {
            fragments.beginTransaction()
                    .replace(R.id.frame_container, new MainFragment())
                    .commit();
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        BottomNavigationView navigation = findViewById(R.id.bottom_navigation);
        navigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment fragment;
            if (id == R.id.main) {
                fragment = new MainFragment();
            } else if (id == R.id.popular) {
                fragment = new PopularFragment();
            } else if (id == R.id.movie || id == R.id.top) {
                fragment = new UpcomingFragment();
            } else if (id == R.id.serials) {
                fragment = new SeriesFragment();
            } else {
                return false;
            }
            toolbar.setSubtitle(id == R.id.main ? null : item.getTitle());
            fragments.beginTransaction()
                    .replace(R.id.frame_container, fragment)
                    .commit();
            return true;
        });

        fragments.addOnBackStackChangedListener(this::updateTabSubtitle);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        updateTabSubtitle();
    }

    private void updateTabSubtitle() {
        if (getSupportFragmentManager().getBackStackEntryCount() == 0) {
            BottomNavigationView navigation = findViewById(R.id.bottom_navigation);
            Toolbar toolbar = findViewById(R.id.toolbar);
            int id = navigation.getSelectedItemId();
            toolbar.setSubtitle(id == R.id.main ? null : navigation.getMenu().findItem(id).getTitle());
        }
    }
}
