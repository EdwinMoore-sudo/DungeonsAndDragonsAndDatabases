package com.example.dungeonsdragonsdatabases;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Background thread that fetches the list of spells from the D&D 5e API,
 * retrieves individual spell details, inserts them into Room, and reports progress.
 */
public class SpellThread extends Thread {

    private static final String TAG = "SpellThread";
    private static final String SPELLS_LIST_URL = "https://www.dnd5eapi.co/api/spells";
    private static final String API_BASE_URL = "https://www.dnd5eapi.co";

    public interface OnSpellsLoadedListener {
        void onProgressUpdate(int current, int total);
        void onSpellsLoaded(List<Spell> spells);
    }

    private final Context appContext;
    private final OnSpellsLoadedListener listener;

    public SpellThread(Context context, OnSpellsLoadedListener listener) {
        this.appContext = context.getApplicationContext();
        this.listener = listener;
    }

    @Override
    public void run() {
        List<Spell> loadedSpells = new ArrayList<>();

        try {
            // 1. Fetch the top-level index of all spells
            String listJson = fetchJson(SPELLS_LIST_URL);
            JSONObject rootObject = new JSONObject(listJson);
            JSONArray resultsArray = rootObject.getJSONArray("results");

            // Use the API's count
            int apiCount = rootObject.optInt("count", resultsArray.length());
            int total = Math.min(resultsArray.length(), apiCount);

            DDHandlingDatabase db = DDHandlingDatabase.getInstance(appContext);

            // 2. Fetch details for each spell and save to Room
            for (int i = 0; i < total; i++) {
                JSONObject item = resultsArray.getJSONObject(i);
                String detailUrl = API_BASE_URL + item.getString("url");

                Spell spell = parseSpell(fetchJson(detailUrl));
                if (spell != null) {
                    db.spellDAO().insertSpell(spell);
                    loadedSpells.add(spell);
                }

                if (listener != null) {
                    listener.onProgressUpdate(i + 1, total);
                }
            }
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Error fetching spells from API", e);
        }

        if (listener != null) {
            listener.onSpellsLoaded(loadedSpells);
        }
    }

    private String fetchJson(String urlString) throws IOException {
        HttpURLConnection connection = null;
        BufferedReader reader = null;
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + responseCode + " for " + urlString);
            }

            reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {
                }
            }
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private Spell parseSpell(String jsonString)
    {
        try {
            JSONObject obj = new JSONObject(jsonString);

            String name = obj.optString("name", "Unknown Spell");
            String level = formatLevel(obj.optInt("level", 0));
            String castingTime = obj.optString("casting_time", "");
            String range = obj.optString("range", "");

            JSONArray componentsArr = obj.optJSONArray("components");
            String components = joinJsonArray(componentsArr, ", ");

            String duration = obj.optString("duration", "");

            JSONObject schoolObj = obj.optJSONObject("school");
            String school = (schoolObj != null) ? schoolObj.optString("name", "") : "";

            JSONObject dcObj = obj.optJSONObject("dc");
            String saveOrDc = "";
            if (dcObj != null) {
                JSONObject dcType = dcObj.optJSONObject("dc_type");
                saveOrDc = (dcType != null) ? dcType.optString("name", "") + " Save" : "";
            }

            String damageType = "";
            JSONObject damageObj = obj.optJSONObject("damage");
            if (damageObj != null) {
                JSONObject dmgTypeObj = damageObj.optJSONObject("damage_type");
                damageType = (dmgTypeObj != null) ? dmgTypeObj.optString("name", "") : "";
            }

            String description = joinJsonArray(obj.optJSONArray("desc"), "\n");

            // Matches the Spell(boolean isCustom, String[] fields) structure seen earlier;
            // adjust array order or fields to match your Spell entity constructor.
            return new Spell(false, new String[]{
                    name,
                    level,
                    castingTime,
                    range,
                    components,
                    duration,
                    school,
                    saveOrDc,
                    damageType,
                    description
            });
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing spell JSON", e);
            return null;
        }
    }

    private String formatLevel(int level) {
        switch(level) {
            case 0:
                return "Cantrip";
            case 1:
                return "1st";
            case 2:
                return "2nd";
            case 3:
                return "3rd";
            default:
                return level + "th";
        }
    }

    private String joinJsonArray(JSONArray array, String delimiter)
    {
        if (array == null || array.length() == 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < array.length(); i++) {
            if (i > 0) sb.append(delimiter);
            sb.append(array.optString(i, ""));
        }
        return sb.toString();
    }
}