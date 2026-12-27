package com.example.dungeonsdragonsdatabases;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import java.util.List;
import java.util.concurrent.Executors;

/**
 * Home page for app. Checks or fetches monsters, items, and then spells on load,
 * then lets the user choose between Monsters, Items, or Spells. -T
 */
public class HomeFragment extends Fragment {

    public HomeFragment() {
    }

    public static HomeFragment newInstance() {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        Button bMonsters = view.findViewById(R.id.b_monsters);
        Button bItems = view.findViewById(R.id.b_items);
        Button bSpells = view.findViewById(R.id.b_entry);
        ProgressBar pbLoading = view.findViewById(R.id.pb_loading_monsters);
        TextView tvStatus = view.findViewById(R.id.tv_loading_status);

        MainActivity activity = (MainActivity) requireActivity();

        // Go to category page: Monsters (1), Items (2), or Spells (3) -T
        bMonsters.setOnClickListener(v -> activity.loadUpCategoryFragment(1));
        bItems.setOnClickListener(v -> activity.loadUpCategoryFragment(2));
        bSpells.setOnClickListener(v -> activity.loadUpCategoryFragment(3));

        // Hide category buttons while checking Room or fetching data from the API -T
        setCategoryButtonsVisible(View.GONE, bMonsters, bItems, bSpells);
        pbLoading.setVisibility(View.VISIBLE);
        tvStatus.setText("Downloading monsters...");
        tvStatus.setVisibility(View.VISIBLE);

        // Grab application context safely before entering the background thread -T
        Context appContext = requireContext().getApplicationContext();

        // Check Room on a background thread so we don't block the UI thread -T
        Executors.newSingleThreadExecutor().execute(() -> {
            DDHandlingDatabase db = DDHandlingDatabase.getInstance(appContext);
            // Step 1: Monsters -> Step 2: Items -> Step 3: Spells -T
            checkOrFetchMonsters(db, appContext, pbLoading, tvStatus, bMonsters, bItems, bSpells);
        });

        return view;
    }

    /** Step 1: Checks Room for monsters and downloads them with MonsterThread before items. -T */
    private void checkOrFetchMonsters(DDHandlingDatabase db,
                                      Context appContext,
                                      ProgressBar pbLoading,
                                      TextView tvStatus,
                                      Button bMonsters,
                                      Button bItems,
                                      Button bSpells) {
        List<Monster> existingMonsters = db.monsterDAO().getAllMonsters();

        if (!existingMonsters.isEmpty())
        {
            // Monsters are already cached; move on to items next -T
            checkOrFetchItems(db, appContext, pbLoading, tvStatus, bMonsters, bItems, bSpells);
            return;
        }

        // Database has no monsters yet; fetch them via MonsterThread and update progress -T
        MonsterThread monsterThread = new MonsterThread(appContext, new MonsterThread.OnMonstersLoadedListener() {
            @Override
            public void onProgressUpdate(int current, int total) {
                Activity act = getActivity();
                if (act == null || !isAdded()) return;
                act.runOnUiThread(() -> {
                    if (!isAdded() || getView() == null) return;
                    tvStatus.setText("Downloading monsters: (" + current + "/" + total + ")");
                });
            }

            @Override
            public void onMonstersLoaded(List<Monster> monsters) {
                // Once monsters finish downloading, move on to items -T
                checkOrFetchItems(db, appContext, pbLoading, tvStatus, bMonsters, bItems, bSpells);
            }
        });
        monsterThread.start();
    }

    /** Checks Room for items and downloads them with ItemThread before spells. -T */
    private void checkOrFetchItems(DDHandlingDatabase db,
                                   Context appContext,
                                   ProgressBar pbLoading,
                                   TextView tvStatus,
                                   Button bMonsters,
                                   Button bItems,
                                   Button bSpells) {
        List<Item> existingItems = db.itemDAO().getAllItems();

        if (!existingItems.isEmpty())
        {
            // Items are already cached; move on to spells next -T
            checkOrFetchSpells(db, appContext, pbLoading, tvStatus, bMonsters, bItems, bSpells);
            return;
        }

        // Database has no items yet; show loading status and fetch via ItemThread -T
        Activity startAct = getActivity();
        if (startAct != null && isAdded()) {
            startAct.runOnUiThread(() -> {
                if (!isAdded() || getView() == null) return;
                setCategoryButtonsVisible(View.GONE, bMonsters, bItems, bSpells);
                pbLoading.setVisibility(View.VISIBLE);
                tvStatus.setText("Downloading items...");
                tvStatus.setVisibility(View.VISIBLE);
            });
        }

        ItemThread itemThread = new ItemThread(appContext, new ItemThread.OnItemsLoadedListener()
        {
            @Override
            public void onProgressUpdate(int current, int total)
            {
                Activity act = getActivity();
                if (act == null || !isAdded()) return;
                act.runOnUiThread(() -> {
                    if (!isAdded() || getView() == null) return;
                    tvStatus.setText("Downloading items: (" + current + "/" + total + ")");
                });
            }

            @Override
            public void onItemsLoaded(List<Item> items)
            {
                // Once items finish downloading, move on to spells -T
                checkOrFetchSpells(db, appContext, pbLoading, tvStatus, bMonsters, bItems, bSpells);
            }
        });
        itemThread.start();
    }

    /** Checks Room for spells and downloads them with SpellThread last. -T */
    private void checkOrFetchSpells(DDHandlingDatabase db,
                                    Context appContext,
                                    ProgressBar pbLoading,
                                    TextView tvStatus,
                                    Button bMonsters,
                                    Button bItems,
                                    Button bSpells) {
        List<Spell> existingSpells = db.spellDAO().getAllSpells();

        if (!existingSpells.isEmpty())
        {
            // All three categories are cached locally; reveal the category buttons! -T
            hideLoadingAndShowButtons(pbLoading, tvStatus, bMonsters, bItems, bSpells);
            return;
        }

        // Database has no spells yet; show loading status and fetch via SpellThread -T
        Activity startAct = getActivity();
        if (startAct != null && isAdded())
        {
            startAct.runOnUiThread(() -> {
                if (!isAdded() || getView() == null) return;
                setCategoryButtonsVisible(View.GONE, bMonsters, bItems, bSpells);
                pbLoading.setVisibility(View.VISIBLE);
                tvStatus.setText("Downloading spells...");
                tvStatus.setVisibility(View.VISIBLE);
            });
        }

        SpellThread spellThread = new SpellThread(appContext, new SpellThread.OnSpellsLoadedListener()
        {
            @Override
            public void onProgressUpdate(int current, int total) {
                Activity act = getActivity();
                if (act == null || !isAdded()) return;
                act.runOnUiThread(() -> {
                    if (!isAdded() || getView() == null) return;
                    tvStatus.setText("Downloading spells: (" + current + "/" + total + ")");
                });
            }

            @Override
            public void onSpellsLoaded(List<Spell> spells)
            {
                // Hide loading UI and display the category buttons once all downloads finish -T
                hideLoadingAndShowButtons(pbLoading, tvStatus, bMonsters, bItems, bSpells);
            }
        });
        spellThread.start();
    }

    /** Hides the loading spinner and status text and reveals the category buttons. -T */
    private void hideLoadingAndShowButtons(ProgressBar pbLoading,
                                           TextView tvStatus,
                                           Button bMonsters,
                                           Button bItems,
                                           Button bSpells) {
        Activity act = getActivity();
        if (act == null || !isAdded()) return;
        act.runOnUiThread(() -> {
            if (!isAdded() || getView() == null) return;
            pbLoading.setVisibility(View.GONE);
            tvStatus.setVisibility(View.GONE);
            setCategoryButtonsVisible(View.VISIBLE, bMonsters, bItems, bSpells);
        });
    }

    /** Updates the visibility state for all provided category buttons at once. -T */
    private void setCategoryButtonsVisible(int visibility, Button... buttons) {
        for (Button button : buttons) {
            button.setVisibility(visibility);
        }
    }
}