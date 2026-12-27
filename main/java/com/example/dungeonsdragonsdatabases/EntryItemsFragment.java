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
 * Details/pager fragment for viewing a single Item at a time, stepping through
 * items, andediting or deleting custom entries. -T
 */
public class EntryItemsFragment extends Fragment
{
    // Shared list snapshot passed from the caller when opening this fragment -T
    private static List<Item> sharedItemList = new ArrayList<>();

    // Argument key for the initial item index in the list -T
    private static final String ARG_START_INDEX = "start_index";

    // Local copy of items and current index being displayed -T
    private List<Item> itemList = new ArrayList<>();
    private int currentIndex = 0;

    private TextView tvItemName;
    private TextView tvItemDetails;
    private Button bPrev;
    private Button bNext;
    private Button bBack;
    private Button bEdit;
    private Button bDelete;

    public EntryItemsFragment() {}

    /** Creates an instance starting at startIndex with a copy of the provided items. -T */
    public static EntryItemsFragment newInstance(List<Item> items, int startIndex)
    {
        sharedItemList = (items != null) ? new ArrayList<>(items) : new ArrayList<>();
        EntryItemsFragment fragment = new EntryItemsFragment();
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
        itemList = new ArrayList<>(sharedItemList);
        if (getArguments() != null)
            currentIndex = getArguments().getInt(ARG_START_INDEX, 0);

        clampIndex();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState)
    {
        return inflater.inflate(R.layout.fragment_entry_items, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState)
    {
        super.onViewCreated(view, savedInstanceState);

        tvItemName = view.findViewById(R.id.tv_name);
        tvItemDetails = view.findViewById(R.id.tv_details);
        bPrev = view.findViewById(R.id.b_prev_item);
        bNext = view.findViewById(R.id.b_next_item);
        bBack = view.findViewById(R.id.b_back);
        bEdit = view.findViewById(R.id.b_edit);
        bDelete = view.findViewById(R.id.b_delete);

        // Refresh the displayed item if NEItemsFragment updates this entry -T
        getParentFragmentManager().setFragmentResultListener("ne_items_result", getViewLifecycleOwner(), (requestKey, bundle) -> {
            if (bundle.getBoolean("item_updated", false))
            {
                String[] updatedFields = bundle.getStringArray("updated_item_fields");
                int updatedId = bundle.getInt("updated_item_id", 0);
                Item current = getCurrentItem();
                if (current != null && updatedFields != null && updatedFields.length == 4)
                {
                    Item updatedItem = new Item(true, updatedFields);
                    updatedItem.setItemID(updatedId != 0 ? updatedId : current.getItemID());
                    itemList.set(currentIndex, updatedItem);

                    int sharedIdx = sharedItemList.indexOf(current);
                    if (sharedIdx >= 0)
                    {
                        sharedItemList.set(sharedIdx, updatedItem);
                    }
                    displayCurrentItem();
                }
            }
        });

        // Assign navigation and custom-item action buttons -T
        if (bBack != null)
            bBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());


        if (bPrev != null)
            bPrev.setOnClickListener(v -> previousItem());
        if (bNext != null)
            bNext.setOnClickListener(v -> nextItem());


        if (bEdit != null)
            bEdit.setOnClickListener(v -> editItem());
        if (bDelete != null)
            bDelete.setOnClickListener(v -> showDeleteDialog());

        displayCurrentItem();
    }

    /** Returns the currently selected Item, or null if the list is empty. -T */
    public Item getCurrentItem()
    {
        if (itemList == null || itemList.isEmpty()) return null;
        clampIndex();
        return itemList.get(currentIndex);
    }

    /** Moves to the previous item in itemList if not already at the start. -T */
    public void previousItem()
    {
        if (itemList == null || itemList.isEmpty()) return;
        if (currentIndex > 0)
        {
            currentIndex--;
            displayCurrentItem();
        }
    }

    /** Moves to the next item in itemList if not already t the end. -T */
    public void nextItem()
    {
        if (itemList == null || itemList.isEmpty()) return;
        if (currentIndex < itemList.size() - 1) {
            currentIndex++;
            displayCurrentItem();
        }
    }

    /** Keeps currentIndex within the itemList. -T */
    private void clampIndex()
    {
        if (itemList == null || itemList.isEmpty())
        {
            currentIndex = 0;
            return;
        }
        if (currentIndex < 0) currentIndex = 0;
        if (currentIndex >= itemList.size()) currentIndex = itemList.size() - 1;
    }

    /** Populates name/details text and updates Prev/Next and Edit/Delete button states. -T */
    private void displayCurrentItem()
    {
        Item current = getCurrentItem();
        if (current == null)
        {
            if (tvItemName != null) tvItemName.setText("No Item");
            if (tvItemDetails != null) tvItemDetails.setText("");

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

        if (tvItemName != null) tvItemName.setText(current.getName());

        if (tvItemDetails != null)
        {
            String details = "Category: " + current.getCat() + "\n"
                    + "Rarity: " + current.getRarity() + "\n\n"
                    + "Description\n" + current.getDesc();
            tvItemDetails.setText(details);
        }

        if (bPrev != null) bPrev.setEnabled(currentIndex > 0);
        if (bNext != null) bNext.setEnabled(currentIndex < itemList.size() - 1);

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
    private void editItem()
    {
        Item current = getCurrentItem();
        if (current == null || !current.isCustom() || !isAdded()) return;

        View view = getView();
        if (!(view != null && view.getParent() instanceof ViewGroup)) return;
        int containerId = ((ViewGroup) view.getParent()).getId();
        if (containerId == View.NO_ID) return;

        NEItemsFragment editFragment = NEItemsFragment.newInstanceForEdit(current);
        getParentFragmentManager()
                .beginTransaction()
                .replace(containerId, editFragment)
                .addToBackStack(null)
                .commit();
    }

    /** Prompts the user to confirm before deleting the current custom item. -T */
    private void showDeleteDialog()
    {
        Item current = getCurrentItem();
        if (current == null || !current.isCustom() || !isAdded()) return;

        String message = "You are about to delete " + current.getName()
                + ".\n\nAre you sure you want to delete it?";

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Warning")
                .setMessage(message)
                .setPositiveButton("Continue Deleting", (dialog, which) -> deleteItem())
                .setNegativeButton("Go Back", (dialog, which) -> dialog.dismiss())
                .show();
    }

    /** Deletes the current custom item from Room off-thread, updates lists, and pops back. -T */
    private void deleteItem()
    {
        Item current = getCurrentItem();
        if (current == null || !current.isCustom() || !isAdded()) return;

        // Prevent duplicate taps while the database delete is cunning -T
        if (bDelete != null)
            bDelete.setEnabled(false);

        final int indexToRemove = currentIndex;
        final Context appContext = requireContext().getApplicationContext();

        Executors.newSingleThreadExecutor().execute(() -> {
            DDHandlingDatabase db = DDHandlingDatabase.getInstance(appContext);
            db.itemDAO().deleteItem(current);

            Activity activity = getActivity();
            if (activity != null && isAdded())
            {
                activity.runOnUiThread(() -> {
                    if (!isAdded()) return;

                    if (indexToRemove >= 0 && indexToRemove < itemList.size())
                    {
                        itemList.remove(indexToRemove);
                    }
                    sharedItemList.remove(current);

                    // Notify parent/library and return to the previous screen -T
                    Bundle result = new Bundle();
                    result.putBoolean("item_deleted", true);
                    getParentFragmentManager().setFragmentResult("entry_items_result", result);
                    getParentFragmentManager().popBackStack();
                });
            }
        });
    }
}