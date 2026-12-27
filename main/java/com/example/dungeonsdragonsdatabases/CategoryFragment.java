package com.example.dungeonsdragonsdatabases;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

/**
 * Category Page for app. This is where the user
 * will either create a new entry for this category,
 * or look at pre-existing entries. -T
 */
public class CategoryFragment extends Fragment {

    private static final String ARG_CATEGORY = "which_category";

    /** What category is being display, Monsters:1, Items:2, Spells:3 -T */
    int whichCategory;

    public CategoryFragment() {
    }

    public static CategoryFragment newInstance(int whichCategory) {
        CategoryFragment fragment = new CategoryFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_CATEGORY, whichCategory);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            whichCategory = getArguments().getInt(ARG_CATEGORY, 1);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        MainActivity activity = (MainActivity) requireActivity();

        // Contains the view to get other view references -T
        View view = inflater.inflate(R.layout.fragment_category, container, false);

        TextView tvCategory = view.findViewById(R.id.tv_category);
        tvCategory.setText("" + activity.getCategories().get(whichCategory));

        Log.i("Categories", "" + whichCategory);

        // Sets up bnv and fm to switch between library and new entry -T
        BottomNavigationView bnvCategory = view.findViewById(R.id.bnv_category);

        FragmentManager fm = getChildFragmentManager();

        // If this is the first time the Category Page open it will display library -T
        if (savedInstanceState == null) {
            CategoryLibraryFragment initialLibraryFragment = CategoryLibraryFragment.newInstance(whichCategory);
            fm.beginTransaction()
                    .setReorderingAllowed(true)
                    .replace(R.id.fcv_category, initialLibraryFragment)
                    .commit();

            bnvCategory.setSelectedItemId(R.id.mi_library);
        }


        // Change between library and new entry as the user uses the bottom navigation view -T
        bnvCategory.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {

                FragmentTransaction ft = fm.beginTransaction();
                if(menuItem.getItemId() == R.id.mi_library) // Chooses library -T
                {
                    CategoryLibraryFragment newCategoryLibraryFragment = CategoryLibraryFragment.newInstance(whichCategory);
                    ft.replace(R.id.fcv_category, newCategoryLibraryFragment);
                }
                else if(menuItem.getItemId() == R.id.mi_newEntry) // Chooses new entry -T
                {
                    if(whichCategory == 1)
                        getChildFragmentManager()
                                .beginTransaction()
                                .replace(R.id.fcv_category, NEMonstersFragment.newInstance())
                                .addToBackStack(null)
                                .commit();
                    else if(whichCategory == 2)
                        getChildFragmentManager()
                                .beginTransaction()
                                .replace(R.id.fcv_category, NEItemsFragment.newInstance())
                                .addToBackStack(null)
                                .commit();
                    else if(whichCategory == 3)
                        getChildFragmentManager()
                                .beginTransaction()
                                .replace(R.id.fcv_category, NESpellsFragment.newInstance())
                                .addToBackStack(null)
                                .commit();                }
                ft.commit();

                return true;
            }
        });

        // Exits from category page -T
        Button bExitCategory = view.findViewById(R.id.b_save);
        bExitCategory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activity.loadUpHomeFragment();
            }
        });

        return view;
    }

    public void loadUpEntryFragment()
    {
        FragmentManager fm = getChildFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        if(whichCategory == 1)
            ft.replace(R.id.fcv_category, EntryMonstersFragment.class, null);
        else if(whichCategory == 2)
            ft.replace(R.id.fcv_category, EntryItemsFragment.class, null);
        else if(whichCategory == 3)
            ft.replace(R.id.fcv_category, EntrySpellsFragment.class, null);


        ft.commit();
    }
}
