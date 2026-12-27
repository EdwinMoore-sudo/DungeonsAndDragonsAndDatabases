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
 * Step-by-step wizard fragment for creating a new custom Monster or editing an
 * existing one. -T
 */
public class NEMonstersFragment extends Fragment
{
    // Total number of fileds/steps in the monster creation/edit flow -T
    private static final int TOTAL_STEPS = 11;

    // Keys used to preserve step input and active step across rotation/recreation -T
    private static final String KEY_DATA = "step_data";
    private static final String KEY_STEP = "current_step";

    // Argument and state keys for editing an existing custom Monster -T
    private static final String ARG_EDIT_MODE = "arg_edit_mode";
    private static final String ARG_INITIAL_DATA = "arg_initial_data";
    private static final String ARG_MONSTER_ID = "arg_monster_id";

    // Display names for blank-field warnings -T
    private static final String[] FIELD_LABELS = {
            "Name",
            "Armor Class",
            "Hit Points",
            "Saving Throws",
            "Damage Immunities",
            "Condition Immunities",
            "Languages",
            "Challenge",
            "Proficiency Bonus",
            "Traits",
            "Actions"
    };

    // Prompt headings shown for each step -T
    private static final String[] PROMPT_TITLES = {
            "Enter Monster Name",
            "Enter Monster Armor Class",
            "Enter Monster Hit Points",
            "Enter Monster Saving Throws",
            "Enter Monster Damage Immunities",
            "Enter Monster Condition Immunities",
            "Enter Monster Languages",
            "Enter Monster Challenge",
            "Enter Monster Proficiency Bonus",
            "Enter Monster Traits",
            "Enter Monster Actions"
    };

    // Placeholder hints shown inside etPrompt for each step -T
    private static final String[] PROMPT_HINTS = {
            "e.g. Wax Golem, Tumbler",
            "e.g. 15 (Natural Armor), 17 (Scale Mail)",
            "e.g. 76 (8d12 + 24)",
            "e.g. Dex +4, Con +5, Wis +3",
            "e.g. Fire, Poison, None",
            "e.g. Charmed, Frightened, None",
            "e.g. Common, Draconic, Abyssal",
            "e.g. 1/4, 2, 5 (1,800 XP)",
            "e.g. +2, +3, +4",
            "e.g. Keen Smell, Pack Tactics, Magic Resistance",
            "e.g. Multiattack, Bite (+5 to hit, 2d6 + 3 piercing)"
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
    private int editingItemId = 0;

    public NEMonstersFragment() {}

    public static NEMonstersFragment newInstance() {
        return new NEMonstersFragment();
    }

    /** Creates a fragment instance pre-populated with an existing Item for editing. -T */
    public static NEMonstersFragment newInstanceForEdit(@NonNull Monster monster)
    {
        NEMonstersFragment fragment = new NEMonstersFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_EDIT_MODE, true);
        args.putInt(ARG_MONSTER_ID, monster.getMonsterID());
        args.putStringArray(ARG_INITIAL_DATA, new String[]{
                safeString(monster.getName()),
                safeString(monster.getArmorClass()),
                safeString(monster.getHP()),
                safeString(monster.getSaveThrow()),
                safeString(monster.getDmgImun()),
                safeString(monster.getConImun()),
                safeString(monster.getLanguage()),
                safeString(monster.getChallenge()),
                safeString(monster.getProf()),
                safeString(monster.getTraits()),
                safeString(monster.getActions()),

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
        return inflater.inflate(R.layout.fragment_ne_monsters, container, false);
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
            editingItemId = args.getInt(ARG_MONSTER_ID, 0);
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
            editingItemId = savedInstanceState.getInt(ARG_MONSTER_ID, editingItemId);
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
        outState.putInt(ARG_MONSTER_ID, editingItemId);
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

        saveItem();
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
                .setPositiveButton("Continue Saving", (dialog, which) -> saveItem())
                .setNegativeButton("Go Back", (dialog, which) -> dialog.dismiss())
                .show();
    }

    /** Inserts a new custom Item or updates the existing Item in Room off the UI thread. -T */
    private void saveItem() {
        String name = getTextOrEmpty(data[0]);
        String aC = getTextOrEmpty(data[1]);
        String hP = getTextOrEmpty(data[2]);
        String saveThrow = getTextOrEmpty(data[3]);
        String dmgImun = getTextOrEmpty(data[4]);
        String conImun = getTextOrEmpty(data[5]);
        String lan = getTextOrEmpty(data[5]);
        String chllng = getTextOrEmpty(data[6]);
        String prof = getTextOrEmpty(data[7]);
        String traits = getTextOrEmpty(data[8]);
        String actions = getTextOrEmpty(data[9]);

        final boolean updatingExisting = isEditMode;
        final int targetId = editingItemId;

        Executors.newSingleThreadExecutor().execute(() -> {
            DDHandlingDatabase db = DDHandlingDatabase.getInstance(requireContext().getApplicationContext());

            Monster monsterToSave = new Monster(true, new String[]{
                    name, aC, hP, saveThrow, dmgImun, conImun, lan, chllng, prof, traits, actions, ""
            });

            if (updatingExisting)
            {
                // Preserve primary key so  Room updates the existing row in place -T
                monsterToSave.setMonsterID(targetId);
                db.monsterDAO().updateMonster(monsterToSave);
            }
            else
                db.monsterDAO().insertMonster(monsterToSave);

            if (getActivity() != null && isAdded())
            {
                getActivity().runOnUiThread(() -> {
                    if (!isAdded()) return;
                    Toast.makeText(
                            requireContext(),
                            updatingExisting ? "Monster updated" : "Monster saved",
                            Toast.LENGTH_SHORT
                    ).show();

                    // Notify previous fragment of save/update and return to it -T
                    Bundle result = new Bundle();
                    result.putBoolean(updatingExisting ? "monster_updated" : "monster_saved", true);
                    if (updatingExisting)
                    {
                        result.putInt("updated_monster_id", targetId);
                        result.putStringArray("updated_monster_fields", new String[]{
                                name, aC, hP, saveThrow, dmgImun, conImun, lan, chllng, prof, traits, actions, ""
                        });
                    }
                    getParentFragmentManager().setFragmentResult("ne_monsters_result", result);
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