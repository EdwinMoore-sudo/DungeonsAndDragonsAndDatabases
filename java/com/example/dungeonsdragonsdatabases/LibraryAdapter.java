package com.example.dungeonsdragonsdatabases;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * RecyclerView adapter that renders Monster, Item, and Spell entries inside the category library list,
 * also denotes base and custom entries, as well as opening Entry Fragments when entries are tapped. -T
 */
public class LibraryAdapter extends RecyclerView.Adapter<LibraryAdapter.CustomViewHolder>
{
    /** Holds refernces to the entry button and custom/base tag for each row. -T */
    public static class CustomViewHolder extends RecyclerView.ViewHolder
    {
        Button bEntry;
        TextView tvCustom;

        public CustomViewHolder(@NonNull View itemView)
        {
            super(itemView);

            // Bind row views once when the ViewHolder is created -T
            bEntry = itemView.findViewById(R.id.b_entry);
            tvCustom = itemView.findViewById(R.id.tv_custom);
        }
    }

    // Backing list containing entry models (can be Monster, Spell, or Item objects) -T
    private List<?> items;

    public LibraryAdapter(List<?> items)
    {
        this.items = items;
    }

    @NonNull
    @Override
    public CustomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        // Inflate a single row layout for the RecyclerView -T
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.library_recycle, parent, false);
        return new CustomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomViewHolder holder, int position) {
        Object item = items.get(position);

        if (item instanceof Monster)
        {
            // Bind Monster title and highlight custom monsters over base -T
            Monster currMonster = (Monster) item;

            holder.bEntry.setText(currMonster.getName());
            holder.bEntry.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    // Guard against bad indices if the list is updating -T
                    int adapterPos = holder.getBindingAdapterPosition();
                    if (adapterPos == RecyclerView.NO_POSITION) return;

                    MainActivity mainActivity = findMainActivity(v);
                    if (mainActivity != null)
                    {
                        // Collect all Monster entries so the detail view can step forward/backward -T
                        List<Monster> monsterSublist = new java.util.ArrayList<>();
                        for (Object obj : items) {
                            if (obj instanceof Monster) {
                                monsterSublist.add((Monster) obj);
                            }
                        }
                        mainActivity.openEntryMonstersFragment(monsterSublist, adapterPos);
                    }
                }
            });

            // Either custom or base tag -T
            if (currMonster.isCustom())
            {
                holder.tvCustom.setText("Custom");
                holder.tvCustom.setBackgroundResource(R.drawable.custom_tag_bg_2);
                holder.tvCustom.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.palete1_clr2));
            }
            else
            {
                holder.tvCustom.setText("Base");
                holder.tvCustom.setBackgroundResource(R.drawable.custom_tag_bg);
                holder.tvCustom.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.palete1_clr3));
            }
        }
        else if (item instanceof Item)
        {
            // Bind Item title and highlight custom items over base -T
            Item currItem = (Item) item;

            holder.bEntry.setText(currItem.getName());
            holder.bEntry.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    // Guard against bad indices if the list is updating -T
                    int adapterPos = holder.getBindingAdapterPosition();
                    if (adapterPos == RecyclerView.NO_POSITION) return;

                    MainActivity mainActivity = findMainActivity(v);
                    if (mainActivity != null)
                    {
                        // Collect all Item entries so the detail view can step forward/backward -T
                        List<Item> itemSublist = new java.util.ArrayList<>();
                        for (Object obj : items) {
                            if (obj instanceof Item) {
                                itemSublist.add((Item) obj);
                            }
                        }
                        mainActivity.openEntryItemsFragment(itemSublist, adapterPos);
                    }
                }
            });

            // Either custom or base tag -T
            if (currItem.isCustom())
            {
                holder.tvCustom.setText("Custom");
                holder.tvCustom.setBackgroundResource(R.drawable.custom_tag_bg_2);
                holder.tvCustom.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.palete1_clr2));
            }
            else
            {
                holder.tvCustom.setText("Base");
                holder.tvCustom.setBackgroundResource(R.drawable.custom_tag_bg);
                holder.tvCustom.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.palete1_clr3));
            }
        }
        else if (item instanceof Spell)
        {
            // Bind Spell title and highlight custom spells over base -T
            Spell currSpell = (Spell) item;

            holder.bEntry.setText(currSpell.getName());
            holder.bEntry.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    // Guard against bad indices if the list is updating -T
                    int adapterPos = holder.getBindingAdapterPosition();
                    if (adapterPos == RecyclerView.NO_POSITION) return;

                    MainActivity mainActivity = findMainActivity(v);
                    if (mainActivity != null)
                    {
                        // Collect all Spell entries so the detail view can step forward/backward -T
                        List<Spell> spellSublist = new java.util.ArrayList<>();
                        for (Object obj : items) {
                            if (obj instanceof Spell) {
                                spellSublist.add((Spell) obj);
                            }
                        }
                        mainActivity.openEntrySpellsFragment(spellSublist, adapterPos);
                    }
                }
            });

            // Either custom or base tag -T
            if (currSpell.isCustom())
            {
                holder.tvCustom.setText("Custom");
                holder.tvCustom.setBackgroundResource(R.drawable.custom_tag_bg_2);
                holder.tvCustom.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.palete1_clr2));
            }
            else
            {
                holder.tvCustom.setText("Base");
                holder.tvCustom.setBackgroundResource(R.drawable.custom_tag_bg);
                holder.tvCustom.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.palete1_clr3));
            }
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * Resolves the hosting MainActivity from a row view, checking the hosting fragment first
     * and then unwrapping any ContextWrappers around the view's Context. In essence gets the
     * actual MainActivity. -T
     */
    private MainActivity findMainActivity(View view) {
        try {
            androidx.fragment.app.Fragment fragment = androidx.fragment.app.FragmentManager.findFragment(view);
            if (fragment != null && fragment.getActivity() instanceof MainActivity) {
                return (MainActivity) fragment.getActivity();
            }
        } catch (IllegalStateException ignored) {
        }

        android.content.Context ctx = view.getContext();
        while (ctx instanceof android.content.ContextWrapper)
        {
            if (ctx instanceof MainActivity) {
                return (MainActivity) ctx;
            }
            ctx = ((android.content.ContextWrapper) ctx).getBaseContext();
        }
        return null;
    }

    public void updateItems(List<?> newItems)
    {
        this.items = (newItems != null) ? newItems : new java.util.ArrayList<>();
        notifyDataSetChanged();
    }
}