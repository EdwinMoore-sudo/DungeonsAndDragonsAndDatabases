package com.example.dungeonsdragonsdatabases;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.SparseArray;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

/**
 * Inside of a given category page is this fragment. This will show
 * the individual entries in said category. Will be swapped between
 * itself and one of the various new entry fragments depending on the
 * category. -T
 */
public class CategoryLibraryFragment extends Fragment
{
    private static final String ARG_CATEGORY = "which_category";

    // Persist where we left in sv, both first-visible item and pixel offset per category. -T
    private static final SparseIntArray savedPositions = new SparseIntArray();
    private static final SparseIntArray savedOffsets = new SparseIntArray();
    // Persist the active search query per category across rotation and back navigation. -T
    private static final SparseArray<String> savedSearchQueries = new SparseArray<>();

    // Category ID is passed via arguments. -T
    private int whichCategory;
    private RecyclerView rcvLibrary;
    private LinearLayoutManager layoutManager;
    private EditText etSearch;

    private List<Monster> fullMonsterList = new ArrayList<>();
    private List<Item> fullItemList = new ArrayList<>();
    private List<Spell> fullSpellList = new ArrayList<>();

    private LibraryAdapter adapter;
    private boolean isUpdatingSearchText = false;

    public CategoryLibraryFragment() {}

    /** Creates a new instance of CategoryLibraryFragment based on the given category ID. -T */
    public static CategoryLibraryFragment newInstance(int whichCategory)
    {
        CategoryLibraryFragment fragment = new CategoryLibraryFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_CATEGORY, whichCategory);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        // Read the selected category once when the fragment is created -T
        if (getArguments() != null) {
            whichCategory = getArguments().getInt(ARG_CATEGORY, 0);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState)
    {
        // Inflate the RecyclerView layout for this fragment -T
        return inflater.inflate(R.layout.fragment_category_library, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState)
    {
        super.onViewCreated(view, savedInstanceState);

        // Set up RecyclerView and its LinearLayoutManger -T
        rcvLibrary = view.findViewById(R.id.rcv_library);
        layoutManager = new LinearLayoutManager(requireContext());
        rcvLibrary.setLayoutManager(layoutManager);

        setupSearchBar(view);

        // Capture application context on the main thread before checking Room oof-thread -T
        Context appContext = requireContext().getApplicationContext();

        Executors.newSingleThreadExecutor().execute(() -> {
            DDHandlingDatabase db = DDHandlingDatabase.getInstance(appContext);

            if (whichCategory == 1)
            {
                // Load Monsters from Room and put them on the UI thread if still attached -T
                List<Monster> monsterList = db.monsterDAO().getAllMonsters();
                Activity activity = getActivity();
                if (activity != null && isAdded())
                {
                    activity.runOnUiThread(() -> {
                        if (isAdded() && getView() != null && rcvLibrary != null) {
                            fullMonsterList = new ArrayList<>(monsterList);
                            sortMonstersByName(fullMonsterList);
                            String activeQuery = getSavedQuery();

                            adapter = new LibraryAdapter(buildFilteredMonsterList(activeQuery));
                            rcvLibrary.setAdapter(adapter);
                            setSearchTextSilently(activeQuery);

                            if (activeQuery.trim().isEmpty()) {
                                restoreScrollPosition();
                            }
                        }
                    });
                }
            }
            else if (whichCategory == 2)
            {
                // Load Items from Room and bind them on the UI thread if still attached -T
                List<Item> itemList = db.itemDAO().getAllItems();
                Activity activity = getActivity();
                if (activity != null && isAdded())
                {
                    activity.runOnUiThread(() -> {
                        if (isAdded() && getView() != null && rcvLibrary != null) {
                            fullItemList = new ArrayList<>(itemList);
                            sortItemsByName(fullItemList);
                            String activeQuery = getSavedQuery();

                            adapter = new LibraryAdapter(buildFilteredItemList(activeQuery));
                            rcvLibrary.setAdapter(adapter);
                            setSearchTextSilently(activeQuery);

                            if (activeQuery.trim().isEmpty()) {
                                restoreScrollPosition();
                            }
                        }
                    });
                }
            }
            else if (whichCategory == 3)
            {
                // Load Spells from Room and bind them on the UI thread if still attached -T
                List<Spell> spellList = db.spellDAO().getAllSpells();
                Activity activity = getActivity();
                if (activity != null && isAdded())
                {
                    activity.runOnUiThread(() -> {
                        if (isAdded() && getView() != null && rcvLibrary != null) {
                            fullSpellList = new ArrayList<>(spellList);
                            sortSpellsByName(fullSpellList);
                            String activeQuery = getSavedQuery();

                            adapter = new LibraryAdapter(buildFilteredSpellList(activeQuery));
                            rcvLibrary.setAdapter(adapter);
                            setSearchTextSilently(activeQuery);

                            if (activeQuery.trim().isEmpty()) {
                                restoreScrollPosition();
                            }
                        }
                    });
                }
            }
        });
    }

    /** Record the top visible item index and its vertical offset relative to the RecyclerVie. -T */
    private void saveScrollPosition()
    {
        if (layoutManager != null && rcvLibrary != null) {
            int pos = layoutManager.findFirstVisibleItemPosition();
            int offset = 0;
            View firstView = layoutManager.findViewByPosition(pos);
            if (firstView != null) {
                offset = firstView.getTop() - rcvLibrary.getPaddingTop();
            }
            if (pos != RecyclerView.NO_POSITION) {
                savedPositions.put(whichCategory, pos);
                savedOffsets.put(whichCategory, offset);
            }
        }
    }

    /** Saves the current search text for this category. -T */
    private void saveSearchQuery()
    {
        if (etSearch != null) {
            savedSearchQueries.put(whichCategory, etSearch.getText().toString());
        }
    }

    /** Returns any saved search query for this category, or an empty string. -T */
    private String getSavedQuery()
    {
        String query = savedSearchQueries.get(whichCategory);
        return query != null ? query : "";
    }

    /** Updates the search EditText without re-running filter logic unnecessarily. -T */
    private void setSearchTextSilently(String query)
    {
        if (etSearch == null) return;
        isUpdatingSearchText = true;
        etSearch.setText(query);
        etSearch.setSelection(query.length());
        isUpdatingSearchText = false;
    }

    /** Restores the saved scroll position after the adapter is attached and laid out. -T */
    private void restoreScrollPosition()
    {
        int pos = savedPositions.get(whichCategory, -1);
        int offset = savedOffsets.get(whichCategory, 0);
        if (pos >= 0 && layoutManager != null && rcvLibrary != null) {
            rcvLibrary.post(() -> {
                if (layoutManager != null && rcvLibrary != null) {
                    layoutManager.scrollToPositionWithOffset(pos, offset);
                }
            });
        }
    }

    @Override
    public void onPause()
    {
        super.onPause();

        // Save scroll position and active search query when leaving the fragment. -T
        saveScrollPosition();
        saveSearchQuery();
    }

    @Override
    public void onDestroyView()
    {
        // Save state one last time before the view references get cleared -T
        saveScrollPosition();
        saveSearchQuery();
        super.onDestroyView();
        rcvLibrary = null;
        layoutManager = null;
        etSearch = null;
    }

    private void setupSearchBar(@NonNull View view) {
        etSearch = view.findViewById(R.id.et_searchbar);
        if (etSearch == null) return;

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isUpdatingSearchText) return;
                String currentQuery = s != null ? s.toString() : "";
                savedSearchQueries.put(whichCategory, currentQuery);
                if(whichCategory == 1)
                    filterMonsters(currentQuery);
                else if(whichCategory == 2)
                    filterItems(currentQuery);
                else if(whichCategory == 3)
                    filterSpells(currentQuery);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private List<Monster> buildFilteredMonsterList(String query)
    {
        String trimmed = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        if (trimmed.isEmpty()) return new ArrayList<>(fullMonsterList);


        List<Monster> filtered = new ArrayList<>();
        for(Monster monster : fullMonsterList)
        {
            if (monster.getName() != null &&
                    monster.getName().toLowerCase(Locale.ROOT).contains(trimmed)) {
                filtered.add(monster);
            }
        }

        return filtered;
    }

    private void filterMonsters(String query)
    {
        if (whichCategory != 1 || adapter == null) return;
        adapter.updateItems(buildFilteredMonsterList(query));
    }

    private void sortMonstersByName(List<Monster> list) {
        if (list == null) return;
        list.sort((a, b) -> {
            String nameA = (a != null && a.getName() != null) ? a.getName() : "";
            String nameB = (b != null && b.getName() != null) ? b.getName() : "";
            return nameA.compareToIgnoreCase(nameB);
        });
    }

    private List<Item> buildFilteredItemList(String query)
    {
        String trimmed = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        if(trimmed.isEmpty()) return new ArrayList<>(fullItemList);

        List<Item> filtered = new ArrayList<>();
        for(Item item : fullItemList)
        {
            if(item.getName() != null &&
                    item.getName().toLowerCase(Locale.ROOT).contains(trimmed))
            {
                filtered.add(item);
            }
        }

        return filtered;
    }

    private void filterItems(String query)
    {
        if(whichCategory != 2 || adapter == null) return;
        adapter.updateItems(buildFilteredItemList(query));
    }

    private void sortItemsByName(List<Item> list) {
        if (list == null) return;
        list.sort((a, b) -> {
            String nameA = (a != null && a.getName() != null) ? a.getName() : "";
            String nameB = (b != null && b.getName() != null) ? b.getName() : "";
            return nameA.compareToIgnoreCase(nameB);
        });
    }

    private List<Spell> buildFilteredSpellList(String query)
    {
        String trimmed = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        if(trimmed.isEmpty()) return new ArrayList<>(fullSpellList);

        List<Spell> filtered = new ArrayList<>();
        for(Spell spell : fullSpellList)
        {
            if(spell.getName() != null &&
                    spell.getName().toLowerCase(Locale.ROOT).contains(trimmed))
            {
                filtered.add(spell);
            }
        }

        return filtered;
    }

    private void filterSpells(String query)
    {
        if(whichCategory != 3  || adapter == null) return;
        adapter.updateItems(buildFilteredSpellList(query));
    }

    private void sortSpellsByName(List<Spell> list) {
        if (list == null) return;
        list.sort((a, b) -> {
            String nameA = (a != null && a.getName() != null) ? a.getName() : "";
            String nameB = (b != null && b.getName() != null) ? b.getName() : "";
            return nameA.compareToIgnoreCase(nameB);
        });
    }
}

