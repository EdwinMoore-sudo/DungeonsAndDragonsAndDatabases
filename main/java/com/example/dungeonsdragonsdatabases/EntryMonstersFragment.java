package com.example.dungeonsdragonsdatabases;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

/**
 * Details/pager fragment for viewing a single Monster at a time, stepping through
 * items, andediting or deleting custom entries. -T
 */
public class EntryMonstersFragment extends Fragment
{
    // Shared list snapshot passed from the caller when opening this fragment -T
    private static List<Monster> sharedMonsterList = new ArrayList<>();

    // Argument key for the initial monster index in the list -T
    private static final String ARG_START_INDEX = "start_index";

    // Local copy of monsters and current index being displayed -T
    private List<Monster> monsterList = new ArrayList<>();
    private int currentIndex = 0;

    private TextView tvMonsterName;
    private TextView tvMonsterDetails;
    private Button bPrev;
    private Button bNext;
    private Button bBack;
    private Button bEdit;
    private Button bDelete;

    public EntryMonstersFragment() {}

    /** Creates an instance starting at startIndex with a copy of the provided items. -T */
    public static EntryMonstersFragment newInstance(List<Monster> monsters, int startIndex)
    {
        sharedMonsterList = (monsters != null) ? new ArrayList<>(monsters) : new ArrayList<>();
        EntryMonstersFragment fragment = new EntryMonstersFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_START_INDEX, startIndex);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        // Copy list into instance state and clamp starting position to valid bounds -T
        monsterList = new ArrayList<>(sharedMonsterList);
        if (getArguments() != null)
            currentIndex = getArguments().getInt(ARG_START_INDEX, 0);

        clampIndex();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState)
    {
        return inflater.inflate(R.layout.fragment_entry_monsters, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState)
    {
        super.onViewCreated(view, savedInstanceState);

        tvMonsterName = view.findViewById(R.id.tv_name);
        tvMonsterDetails = view.findViewById(R.id.tv_details);
        bPrev = view.findViewById(R.id.b_prev_monster);
        bNext = view.findViewById(R.id.b_next_monster);
        bBack = view.findViewById(R.id.b_back);
        bEdit = view.findViewById(R.id.b_edit);
        bDelete = view.findViewById(R.id.b_delete);

        // Refresh the displayed item if NEMonstersFragment updates this entry -T
        getParentFragmentManager().setFragmentResultListener("ne_items_result", getViewLifecycleOwner(), (requestKey, bundle) -> {
            if (bundle.getBoolean("monster_updated", false))
            {
                String[] updatedFields = bundle.getStringArray("updated_monster_fields");
                int updatedId = bundle.getInt("updated_monster_id", 0);
                Monster current = getCurrentMonster();
                if (current != null && updatedFields != null && updatedFields.length == 11)
                {
                    Monster updatedMonster = new Monster(true, updatedFields);
                    updatedMonster.setMonsterID(updatedId != 0 ? updatedId : current.getMonsterID());
                    monsterList.set(currentIndex, updatedMonster);

                    int sharedIdx = sharedMonsterList.indexOf(current);
                    if (sharedIdx >= 0)
                    {
                        sharedMonsterList.set(sharedIdx, updatedMonster);
                    }
                    displayCurrentMonster();
                }
            }
        });

        // Assign navigation and custom-item action buttons -T
        if (bBack != null)
            bBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());


        if (bPrev != null)
            bPrev.setOnClickListener(v -> previousMonster());
        if (bNext != null)
            bNext.setOnClickListener(v -> nextMonster());


        if (bEdit != null)
            bEdit.setOnClickListener(v -> editMonster());
        if (bDelete != null)
            bDelete.setOnClickListener(v -> showDeleteDialog());

        displayCurrentMonster();
    }

    /** Returns the currently selected Item, or null if the list is empty. -T */
    public Monster getCurrentMonster()
    {
        if (monsterList == null || monsterList.isEmpty()) return null;
        clampIndex();
        return monsterList.get(currentIndex);
    }

    /** Moves to the previous item in itemList if not already at the start. -T */
    public void previousMonster()
    {
        if (monsterList == null || monsterList.isEmpty()) return;
        if (currentIndex > 0)
        {
            currentIndex--;
            displayCurrentMonster();
        }
    }

    /** Moves to the next item in itemList if not already t the end. -T */
    public void nextMonster()
    {
        if (monsterList == null || monsterList.isEmpty()) return;
        if (currentIndex < monsterList.size() - 1) {
            currentIndex++;
            displayCurrentMonster();
        }
    }

    /** Keeps currentIndex within the itemList. -T */
    private void clampIndex()
    {
        if (monsterList == null || monsterList.isEmpty())
        {
            currentIndex = 0;
            return;
        }
        if (currentIndex < 0) currentIndex = 0;
        if (currentIndex >= monsterList.size()) currentIndex = monsterList.size() - 1;
    }

    /** Populates name/details text and updates Prev/Next and Edit/Delete button states. -T */
    private void displayCurrentMonster()
    {
        Monster current = getCurrentMonster();
        if (current == null)
        {
            if (tvMonsterName != null) tvMonsterName.setText("No Monster");
            if (tvMonsterDetails != null) tvMonsterDetails.setText("");

            if (bPrev != null) bPrev.setEnabled(false);
            if (bNext != null) bNext.setEnabled(false);

            if (bEdit != null)
            {
                bEdit.setVisibility(View.GONE);
                bEdit.setEnabled(false);
            }
            if (bDelete != null)
            {
                bDelete.setVisibility(View.GONE);
                bDelete.setEnabled(false);
            }

            return;
        }

        if (tvMonsterName != null) tvMonsterName.setText(current.getName());

        if (tvMonsterDetails != null)
        {
            String details = current.getDescription() + "\n\n"
                    + "Armor Class: " + current.getArmorClass() + "\n"
                    + "Hit Points: " + current.getHP() + "\n"
                    + "Saving Throws: " + current.getSaveThrow() + "\n\n"
                    + "Damage Immunities: " + current.getDmgImun() + "\n"
                    + "Condition Immunities: " + current.getConImun() + "\n"
                    + "Languages: " + current.getLanguage() + "\n"
                    + "Challenge: " + current.getChallenge() + "\n"
                    + "Proficiency Bonus: " + current.getProf() + "\n\n"
                    + "Traits\n" + current.getTraits() + "\n\n"
                    + "Actions\n" + current.getActions();
            tvMonsterDetails.setText(details);
        }

        if (bPrev != null) bPrev.setEnabled(currentIndex > 0);
        if (bNext != null) bNext.setEnabled(currentIndex < monsterList.size() - 1);

        // Only user-created custom items can be edited or deleted
        boolean canModify = current.isCustom();
        if (bEdit != null)
        {
            bEdit.setVisibility(canModify ? View.VISIBLE : View.GONE);
            bEdit.setEnabled(canModify);
        }
        if (bDelete != null)
        {
            bDelete.setVisibility(canModify ? View.VISIBLE : View.GONE);
            bDelete.setEnabled(canModify);
        }
    }

    /** Opens NEItemsFragment pre-filled with the current item for editing. -T */
    private void editMonster()
    {
        Monster current = getCurrentMonster();
        if (current == null || !current.isCustom() || !isAdded()) return;

        View view = getView();
        if (!(view != null && view.getParent() instanceof ViewGroup)) return;
        int containerId = ((ViewGroup) view.getParent()).getId();
        if (containerId == View.NO_ID) return;

        NEMonstersFragment editFragment = NEMonstersFragment.newInstanceForEdit(current);
        getParentFragmentManager()
                .beginTransaction()
                .replace(containerId, editFragment)
                .addToBackStack(null)
                .commit();
    }

    /** Prompts the user to confirm before deleting the current custom item. -T */
    private void showDeleteDialog()
    {
        Monster current = getCurrentMonster();
        if (current == null || !current.isCustom() || !isAdded()) return;

        String message = "You are about to delete " + current.getName()
                + ".\n\nAre you sure you want to delete it?";

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Warning")
                .setMessage(message)
                .setPositiveButton("Continue Deleting", (dialog, which) -> deleteMonster())
                .setNegativeButton("Go Back", (dialog, which) -> dialog.dismiss())
                .show();
    }

    /** Deletes the current custom monster from Room off-thread, updates lists, and pops back. -T */
    private void deleteMonster()
    {
        Monster current = getCurrentMonster();
        if (current == null || !current.isCustom() || !isAdded()) return;

        // Prevent duplicate taps while the database delete is cunning -T
        if (bDelete != null)
            bDelete.setEnabled(false);

        final int indexToRemove = currentIndex;
        final Context appContext = requireContext().getApplicationContext();

        Executors.newSingleThreadExecutor().execute(() -> {
            DDHandlingDatabase db = DDHandlingDatabase.getInstance(appContext);
            db.monsterDAO().deleteMonster(current);

            Activity activity = getActivity();
            if (activity != null && isAdded())
            {
                activity.runOnUiThread(() -> {
                    if (!isAdded()) return;

                    if (indexToRemove >= 0 && indexToRemove < monsterList.size())
                    {
                        monsterList.remove(indexToRemove);
                    }
                    sharedMonsterList.remove(current);

                    // Notify parent/library and return to the previous screen -T
                    Bundle result = new Bundle();
                    result.putBoolean("monster_deleted", true);
                    getParentFragmentManager().setFragmentResult("entry_monsters_result", result);
                    getParentFragmentManager().popBackStack();
                });
            }
        });
    }
}