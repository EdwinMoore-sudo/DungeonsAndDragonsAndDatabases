package com.example.dungeonsdragonsdatabases;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

/**
 * Step-by-step wizard fragment for creating a new custom Spell or editing an
 * existing one. -T
 */
public class NESpellsFragment extends Fragment
{
    // Total number of fileds/steps in the spell creation/edit flow -T
    private static final int TOTAL_STEPS = 10;

    // Keys used to preserve step input and active step across rotation/recreation -T
    private static final String KEY_DATA = "step_data";
    private static final String KEY_STEP = "current_step";

    // Argument and state keys for editing an existing custom spell -T
    private static final String ARG_EDIT_MODE = "arg_edit_mode";
    private static final String ARG_INITIAL_DATA = "arg_initial_data";
    private static final String ARG_SPELL_ID = "arg_spell_id";

    // Display names for blank-field warnings -T
    private static final String[] FIELD_LABELS = {
            "Name",
            "Level",
            "Casting Time",
            "Range/Area",
            "Components",
            "Duration",
            "School",
            "Attack/Save",
            "Damage/Effect",
            "Description"
    };

    // Prompt headings shown for each step -T
    private static final String[] PROMPT_TITLES = {
            "Enter Spell Name",
            "Enter Spell Level",
            "Enter Spell Casting Time",
            "Enter Spell Range/Area",
            "Enter Spell Components",
            "Enter Spell Duration",
            "Enter Spell School",
            "Enter Spell Attack/Save",
            "Enter Spell Damage/Effect",
            "Enter Spell Description"
    };

    // Placeholder hints shown inside etPrompt for each step -T
    private static final String[] PROMPT_HINTS = {
            "e.g. Awaken Undead, Tears of De-Nia-l",
            "e.g. Cantrip, 1st, 3rd",
            "e.g. 1 action, 1 bonus action, 1 minute",
            "e.g. 150 ft (20-ft radius), Touch, Self",
            "e.g. V, S, M (a tiny ball of bat guano)",
            "e.g. Instantaneous, Concentration, up to 1 minute",
            "e.g. Evocation, Illusion, Abjuration",
            "e.g. DEX Save, Spell Attack, None",
            "e.g. 8d6 Fire, Prone, Restrained",
            "Your flavorful spell description"
    };

    private TextView tvSteps;
    private TextView tvPrompt;
    private EditText etPrompt;
    private Button bNext;
    private Button bPrev;
    private Button bSave;

    // Stores user input for each step; tracks current step index and edit state -T
    private String[] data = new String[TOTAL_STEPS];
    private int currentStep = 0;
    private boolean isEditMode = false;
    private int editingSpellId = 0;

    public NESpellsFragment() {}

    public static NESpellsFragment newInstance() {
        return new NESpellsFragment();
    }

    /** Creates a fragment instance pre-populated with an existing Spell for editing. -T */
    public static NESpellsFragment newInstanceForEdit(@NonNull Spell spell)
    {
        NESpellsFragment fragment = new NESpellsFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_EDIT_MODE, true);
        args.putInt(ARG_SPELL_ID, spell.getSpellID());
        args.putStringArray(ARG_INITIAL_DATA, new String[]{
                safeString(spell.getName()),
                safeString(spell.getLevel()),
                safeString(spell.getCastTime()),
                safeString(spell.getRangeArea()),
                safeString(spell.getComponents()),
                safeString(spell.getDuration()),
                safeString(spell.getSchool()),
                safeString(spell.getAttackSave()),
                safeString(spell.getDamageEffect()),
                safeString(spell.getDescription())
        });
        fragment.setArguments(args);
        return fragment;
    }

    /** Converts null strings to empty strings so UI/Bundle handling stays nll-safe. -T */
    private static String safeString(String value) {
        return value == null ? "" : value;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState)
    {
        return inflater.inflate(R.layout.fragment_ne_spells, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Bind views from the inflated layout -T
        tvSteps = view.findViewById(R.id.tv_steps);
        tvPrompt = view.findViewById(R.id.tv_prompt);
        etPrompt = view.findViewById(R.id.et_prompt);
        bNext = view.findViewById(R.id.b_next);
        bPrev = view.findViewById(R.id.b_prev);
        bSave = view.findViewById(R.id.b_save);

        // Ensure every slot starts as an empty string rather than null -T
        for (int i = 0; i < TOTAL_STEPS; i++)
        {
            if (data[i] == null) data[i] = "";
        }

        // Load initial values if opened in edit mode -T
        Bundle args = getArguments();
        if (args != null && args.getBoolean(ARG_EDIT_MODE, false))
        {
            isEditMode = true;
            editingSpellId = args.getInt(ARG_SPELL_ID, 0);
            String[] initialData = args.getStringArray(ARG_INITIAL_DATA);
            if (initialData != null && initialData.length == TOTAL_STEPS)
            {
                for (int i = 0; i < TOTAL_STEPS; i++) {
                    data[i] = safeString(initialData[i]);
                }
            }
        }

        // Restore saved state after configuration changes (such as rotation) -T
        if (savedInstanceState != null)
        {
            String[] savedData = savedInstanceState.getStringArray(KEY_DATA);
            if (savedData != null && savedData.length == TOTAL_STEPS) data = savedData;
            currentStep = clampStep(savedInstanceState.getInt(KEY_STEP, 0));
            isEditMode = savedInstanceState.getBoolean(ARG_EDIT_MODE, isEditMode);
            editingSpellId = savedInstanceState.getInt(ARG_SPELL_ID, editingSpellId);
        }

        // Assign step navigation and save actions -T
        if (bPrev != null) bPrev.setOnClickListener(v -> prevStep());
        if (bNext != null) bNext.setOnClickListener(v -> nextStep());

        if (bSave != null)
        {
            bSave.setOnClickListener(v -> {
                commitCurrentInput();
                validateAndSave();
            });
        }

        bindStepUi();
    }

    /** Saves whatever the user currently types in etPrompt into data[currentStep] -T */
    private void commitCurrentInput()
    {
        if (etPrompt != null && etPrompt.getText() != null)
            data[currentStep] = etPrompt.getText().toString();
    }

    /** Commits current text and steps backward if not already on step 1. -T */
    private void prevStep() {
        commitCurrentInput();
        if (currentStep > 0)
        {
            currentStep--;
            bindStepUi();
        }
    }

    /** Commits current text and steps forward if not already on the final step. -T */
    private void nextStep()
    {
        commitCurrentInput();
        if (currentStep < TOTAL_STEPS - 1)
        {
            currentStep++;
            bindStepUi();
        }
    }

    /** Keeps a step index within valid bounds -T */
    private int clampStep(int step)
    {
        if (step < 0) return 0;
        if (step >= TOTAL_STEPS) return TOTAL_STEPS - 1;
        return step;
    }

    /** Updates step counter, prompt textm input hint, and nav button states. -T */
    private void bindStepUi()
    {
        if (tvSteps != null) tvSteps.setText("Step " + (currentStep + 1) + " of " + TOTAL_STEPS);
        if (tvPrompt != null) tvPrompt.setText(PROMPT_TITLES[currentStep]);

        if (etPrompt != null)
        {
            etPrompt.setHint(PROMPT_HINTS[currentStep]);
            String existingText = data[currentStep] != null ? data[currentStep] : "";
            etPrompt.setText(existingText);
            etPrompt.setSelection(existingText.length());
        }

        // Dim and disable Prev/Next at the start/end of the step sequence -T
        if (bPrev != null)
        {
            bPrev.setEnabled(currentStep > 0);
            bPrev.setAlpha(currentStep > 0 ? 1.0f : 0.4f);
        }
        if (bNext != null)
        {
            bNext.setEnabled(currentStep < TOTAL_STEPS - 1);
            bNext.setAlpha(currentStep < TOTAL_STEPS - 1 ? 1.0f : 0.4f);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState)
    {
        // Capture active input before the fragment view is destroyed -T
        commitCurrentInput();
        super.onSaveInstanceState(outState);
        outState.putStringArray(KEY_DATA, data);
        outState.putInt(KEY_STEP, currentStep);
        outState.putBoolean(ARG_EDIT_MODE, isEditMode);
        outState.putInt(ARG_SPELL_ID, editingSpellId);
    }

    /** Requires a non-empty name, then warns if any optional fields are blank. -T */
    private void validateAndSave()
    {
        String nameValue = getTextOrEmpty(data[0]);
        if (TextUtils.isEmpty(nameValue))
        {
            Toast.makeText(requireContext(), "You need to enter a name before saving.", Toast.LENGTH_SHORT)
                    .show();

            // Jump back to step 1 so the user can enter a name right away -T
            currentStep = 0;
            bindStepUi();
            if (etPrompt != null) etPrompt.requestFocus();
            return;
        }

        // Collect labels for any empty optional fields -T
        List<String> blankFields = new ArrayList<>();
        for (int i = 1; i < TOTAL_STEPS; i++)
        {
            if (TextUtils.isEmpty(getTextOrEmpty(data[i])))
            {
                blankFields.add(FIELD_LABELS[i]);
            }
        }

        if (!blankFields.isEmpty())
        {
            showBlankFieldsDialog(blankFields);
            return;
        }

        saveSpell();
    }

    /** Asks the user whether to save with blank optional fields or go back to edit. -T */
    private void showBlankFieldsDialog(List<String> blankFields)
    {
        if (!isAdded()) return;

        String message = "The following fields are empty: " + TextUtils.join(", ", blankFields)
                + ".\n\nDo you want to continue saving with them blank or go back and add stuff to them?";

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Empty Fields")
                .setMessage(message)
                .setPositiveButton("Continue Saving", (dialog, which) -> saveSpell())
                .setNegativeButton("Go Back", (dialog, which) -> dialog.dismiss())
                .show();
    }

    /** Inserts a new custom Spell or updates the existing Spell in Room off the UI thread. -T */
    private void saveSpell() {
        String name = getTextOrEmpty(data[0]);
        String lvl = getTextOrEmpty(data[1]);
        String castTime = getTextOrEmpty(data[2]);
        String rangArea = getTextOrEmpty(data[3]);
        String comp = getTextOrEmpty(data[4]);
        String dur = getTextOrEmpty(data[5]);
        String schl = getTextOrEmpty(data[6]);
        String attkSve = getTextOrEmpty(data[7]);
        String dmgEff = getTextOrEmpty(data[8]);
        String desc = getTextOrEmpty(data[9]);
        final boolean updatingExisting = isEditMode;
        final int targetId = editingSpellId;

        Executors.newSingleThreadExecutor().execute(() -> {
            DDHandlingDatabase db = DDHandlingDatabase.getInstance(requireContext().getApplicationContext());

            Spell spellToSave = new Spell(true, new String[]{
                    name, lvl, castTime, rangArea, comp, dur, schl, attkSve, dmgEff, desc
            });

            if (updatingExisting)
            {
                // Preserve primary key so  Room updates the existing row in place -T
                spellToSave.setSpellID(targetId);
                db.spellDAO().updateSpell(spellToSave);
            }
            else
                db.spellDAO().insertSpell(spellToSave);

            if (getActivity() != null && isAdded())
            {
                getActivity().runOnUiThread(() -> {
                    if (!isAdded()) return;
                    Toast.makeText(
                            requireContext(),
                            updatingExisting ? "Spell updated" : "Spell saved",
                            Toast.LENGTH_SHORT
                    ).show();

                    // Notify previous fragment of save/update and return to it -T
                    Bundle result = new Bundle();
                    result.putBoolean(updatingExisting ? "spell_updated" : "spell_saved", true);
                    if (updatingExisting)
                    {
                        result.putInt("updated_spell_id", targetId);
                        result.putStringArray("updated_spell_fields", new String[]{
                                name, lvl, castTime, rangArea, comp, dur, schl, attkSve, dmgEff, desc
                        });
                    }
                    getParentFragmentManager().setFragmentResult("ne_spells_result", result);
                    getParentFragmentManager().popBackStack();
                });
            }
        });
    }

    /** Sagely trims a string or returns an empty string if null. -T */
    private String getTextOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        // Clear view references to prevent memory leaks after view destruction -T
        tvSteps = null;
        tvPrompt = null;
        etPrompt = null;
        bNext = null;
        bPrev = null;
        bSave = null;
    }
}