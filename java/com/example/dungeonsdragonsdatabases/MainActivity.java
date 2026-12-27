package com.example.dungeonsdragonsdatabases;

import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentContainerView;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import java.util.HashMap;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    /** Hashmap for categories, 1:Monsters, 2:Items, 3:Spells -T */
    HashMap<Integer, String> categories;
    FragmentContainerView fcvMain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        fcvMain = findViewById(R.id.fcv_main);

        categories = new HashMap<>();
        categories.put(1, "Monsters");
        categories.put(2, "Items");
        categories.put(3, "Spells");
    }

    /** Opens Home Fragment -T */
    public void loadUpHomeFragment()
    {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        HomeFragment newHomeFragment = HomeFragment.newInstance();
        ft.replace(R.id.fcv_main, newHomeFragment);
        ft.commit();
    }

    /** Opens Category Fragment -T */
    public void loadUpCategoryFragment(int whichCategory)
    {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        CategoryFragment newCategoryFragment = CategoryFragment.newInstance(whichCategory);
        ft.replace(R.id.fcv_main, newCategoryFragment);
        ft.commit();
    }

    /** Returns categories, Monsters:1, Items:2, Spells:3 -T */
    public HashMap<Integer, String> getCategories()
    {
        return categories;
    }

    /** Opens up individual Monster Entry Fragments when we click on an entry button  -T */
    public void openEntryMonstersFragment(List<Monster> monsters, int startIndex)
    {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        EntryMonstersFragment fragment = EntryMonstersFragment.newInstance(monsters, startIndex);
        ft.replace(R.id.fcv_main, fragment);
        ft.addToBackStack(null);
        ft.commit();
    }

    /** Opens up individual Item Entry Fragments when we click on an entry button -T */
    public void openEntryItemsFragment(List<Item> items, int startIndex)
    {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        EntryItemsFragment fragment = EntryItemsFragment.newInstance(items, startIndex);
        ft.replace(R.id.fcv_main, fragment);
        ft.addToBackStack(null);
        ft.commit();
    }

    /** Opens up individual Spell Entry Fragments when we click on an entry button -T */
    public void openEntrySpellsFragment(List<Spell> items, int startIndex)
    {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        EntrySpellsFragment fragment = EntrySpellsFragment.newInstance(items, startIndex);
        ft.replace(R.id.fcv_main, fragment);
        ft.addToBackStack(null);
        ft.commit();
    }
}