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
 * Details/pager fragment for viewing a single Spell at a time, stepping through
 * spells, and editing or deleting custom entries. -T
 */
public class EntrySpellsFragment extends Fragment
{
    // Shared list snapshot passed from the caller when opening this fragment -T
    private static List<Spell> sharedSpellList = new ArrayList<>();

    // Argument key for the initial spell index in the list -T
    private static final String ARG_START_INDEX = "start_index";

    // Local copy of spells and current index being displayed -T
    private List<Spell> spellList = new ArrayList<>();
    private int currentIndex = 0;

    private TextView tvSpellName;
    private TextView tvSpellDetails;
    private Button bPrev;
    private Button bNext;
    private Button bBack;
    private Button bEdit;
    private Button bDelete;

    public EntrySpellsFragment() {}

    /** Creates an instance starting at startIndex with a copy of the provided spells. -T */
    public static EntrySpellsFragment newInstance(List<Spell> spells, int startIndex)
    {
        sharedSpellList = (spells != null) ? new ArrayList<>(spells) : new ArrayList<>();
        EntrySpellsFragment fragment = new EntrySpellsFragment();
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
        spellList = new ArrayList<>(sharedSpellList);
        if (getArguments() != null)
            currentIndex = getArguments().getInt(ARG_START_INDEX, 0);

        clampIndex();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState)
    {
        return inflater.inflate(R.layout.fragment_entry_spells, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState)
    {
        super.onViewCreated(view, savedInstanceState);

        tvSpellName = view.findViewById(R.id.tv_name);
        tvSpellDetails = view.findViewById(R.id.tv_details);
        bPrev = view.findViewById(R.id.b_prev_spell);
        bNext = view.findViewById(R.id.b_next_spell);
        bBack = view.findViewById(R.id.b_back);
        bEdit = view.findViewById(R.id.b_edit);
        bDelete = view.findViewById(R.id.b_delete);

        // Refresh the displayed spell if NESpellsFragment updates this entry -T
        getParentFragmentManager().setFragmentResultListener("ne_spells_result", getViewLifecycleOwner(), (requestKey, bundle) -> {
            if (bundle.getBoolean("spell_updated", false))
            {
                String[] updatedFields = bundle.getStringArray("updated_spell_fields");
                int updatedId = bundle.getInt("updated_spell_id", 0);
                Spell current = getCurrentSpell();
                if (current != null && updatedFields != null && updatedFields.length == 10)
                {
                    Spell updatedSpell = new Spell(true, updatedFields);
                    updatedSpell.setSpellID(updatedId != 0 ? updatedId : current.getSpellID());
                    spellList.set(currentIndex, updatedSpell);

                    int sharedIdx = sharedSpellList.indexOf(current);
                    if (sharedIdx >= 0)
                    {
                        sharedSpellList.set(sharedIdx, updatedSpell);
                    }
                    displayCurrentSpell();
                }
            }
        });

        // Assign navigation and custom-spell action buttons -T
        if (bBack != null)
            bBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());


        if (bPrev != null)
            bPrev.setOnClickListener(v -> previousSpell());
        if (bNext != null)
            bNext.setOnClickListener(v -> nextSpell());


        if (bEdit != null)
            bEdit.setOnClickListener(v -> editSpell());
        if (bDelete != null)
            bDelete.setOnClickListener(v -> showDeleteDialog());

        displayCurrentSpell();
    }

    /** Returns the currently selected Spell, or null if the list is empty. -T */
    public Spell getCurrentSpell()
    {
        if (spellList == null || spellList.isEmpty()) return null;
        clampIndex();
        return spellList.get(currentIndex);
    }

    /** Moves to the previous spell in spellList if not already at the start. -T */
    public void previousSpell()
    {
        if (spellList == null || spellList.isEmpty()) return;
        if (currentIndex > 0)
        {
            currentIndex--;
            displayCurrentSpell();
        }
    }

    /** Moves to the next spell in spellList if not already t the end. -T */
    public void nextSpell()
    {
        if (spellList == null || spellList.isEmpty()) return;
        if (currentIndex < spellList.size() - 1) {
            currentIndex++;
            displayCurrentSpell();
        }
    }

    /** Keeps currentIndex within the spellList. -T */
    private void clampIndex()
    {
        if (spellList == null || spellList.isEmpty())
        {
            currentIndex = 0;
            return;
        }
        if (currentIndex < 0) currentIndex = 0;
        if (currentIndex >= spellList.size()) currentIndex = spellList.size() - 1;
    }

    /** Populates name/details text and updates Prev/Next and Edit/Delete button states. -T */
    private void displayCurrentSpell()
    {
        Spell current = getCurrentSpell();
        if (current == null)
        {
            if (tvSpellName != null) tvSpellName.setText("No Spell");
            if (tvSpellDetails != null) tvSpellDetails.setText("");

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

        if (tvSpellName != null) tvSpellName.setText(current.getName());

        if (tvSpellName != null)
        {
            String details = "Level: " + current.getLevel() + "\n"
                    + "School: " + current.getSchool() + "\n"
                    + "Casting Time: " + current.getCastTime() + "\n"
                    + "Range: " + current.getRangeArea() + "\n"
                    + "Components: " + current.getComponents() + "\n"
                    + "Duration: " + current.getDuration() + "\n\n"
                    + "Description\n" + current.getDescription();
            tvSpellDetails.setText(details);
        }

        if (bPrev != null) bPrev.setEnabled(currentIndex > 0);
        if (bNext != null) bNext.setEnabled(currentIndex < spellList.size() - 1);

        // Only user-created custom spells can be edited or deleted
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

    /** Opens NESpellsFragment pre-filled with the current spell for editing. -T */
    private void editSpell()
    {
        Spell current = getCurrentSpell();
        if (current == null || !current.isCustom() || !isAdded()) return;

        View view = getView();
        if (!(view != null && view.getParent() instanceof ViewGroup)) return;
        int containerId = ((ViewGroup) view.getParent()).getId();
        if (containerId == View.NO_ID) return;

        NESpellsFragment editFragment = NESpellsFragment.newInstanceForEdit(current);
        getParentFragmentManager()
                .beginTransaction()
                .replace(containerId, editFragment)
                .addToBackStack(null)
                .commit();
    }

    /** Prompts the user to confirm before deleting the current custom spell. -T */
    private void showDeleteDialog()
    {
        Spell current = getCurrentSpell();
        if (current == null || !current.isCustom() || !isAdded()) return;

        String message = "You are about to delete " + current.getName()
                + ".\n\nAre you sure you want to delete it?";

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Warning")
                .setMessage(message)
                .setPositiveButton("Continue Deleting", (dialog, which) -> deleteSpell())
                .setNegativeButton("Go Back", (dialog, which) -> dialog.dismiss())
                .show();
    }

    /** Deletes the current custom spell from Room off-thread, updates lists, and pops back. -T */
    private void deleteSpell()
    {
        Spell current = getCurrentSpell();
        if (current == null || !current.isCustom() || !isAdded()) return;

        // Prevent duplicate taps while the database delete is cunning -T
        if (bDelete != null)
            bDelete.setEnabled(false);

        final int indexToRemove = currentIndex;
        final Context appContext = requireContext().getApplicationContext();

        Executors.newSingleThreadExecutor().execute(() -> {
            DDHandlingDatabase db = DDHandlingDatabase.getInstance(appContext);
            db.spellDAO().deleteSpell(current);

            Activity activity = getActivity();
            if (activity != null && isAdded())
            {
                activity.runOnUiThread(() -> {
                    if (!isAdded()) return;

                    if (indexToRemove >= 0 && indexToRemove < spellList.size())
                    {
                        spellList.remove(indexToRemove);
                    }
                    sharedSpellList.remove(current);

                    // Notify parent/library and return to the previous screen -T
                    Bundle result = new Bundle();
                    result.putBoolean("spell_deleted", true);
                    getParentFragmentManager().setFragmentResult("entry_spells_result", result);
                    getParentFragmentManager().popBackStack();
                });
            }
        });
    }
}