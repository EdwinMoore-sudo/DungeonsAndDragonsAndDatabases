package com.example.dungeonsdragonsdatabases;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Background thread that fetchaes D&D 5e monsters from the API
 * and saves them into the Room databse when local monster data is needed -T
 */
public class MonsterThread extends Thread {

    private static final String MONS_LIST_URL = "https://www.dnd5eapi.co/api/2014/monsters";
    private static final String API_BASE_URL = "https://www.dnd5eapi.co";

    /**
     * This is a callback interface that will be called to report fetch
     * progress and completion -T
     */
    public interface OnMonstersLoadedListener
    {
        void onProgressUpdate(int current, int total);
        void onMonstersLoaded(List<Monster> monsters);
    }

    // Having this application context will prevent a memory leak if one of the fragments
    // or the activity is destroyed mid-fetch -T
    private final Context appContext;
    private final OnMonstersLoadedListener listener;

    public MonsterThread(Context context, OnMonstersLoadedListener listener) {
        this.appContext = context.getApplicationContext();
        this.listener = listener;
    }

    @Override
    public void run() {
        List<Monster> fetchedMonsters = new ArrayList<>();

        try
        {
            // Fetches the entire list of monsters from the API
            String listJson = fetchUrl(MONS_LIST_URL);
            if (listJson == null)
            {
                notifyComplete(fetchedMonsters);
                return;
            }

            // The first level only contains a "count" and "results" array
            JSONObject rootObject = new JSONObject(listJson);
            JSONArray resultsArray = rootObject.getJSONArray("results");

            // Use the API's count
            int apiCount = rootObject.optInt("count", resultsArray.length());
            int total = Math.min(resultsArray.length(), apiCount);

            // Our database to use to ad the monsters to
            DDHandlingDatabase db = DDHandlingDatabase.getInstance(appContext);

            // Loop through each monster summary, fetch all of its stats and save them
            for (int i = 0; i < total; i++)
            {
                // Reports the progress of the download, user sees (1 of 334) and so on
                notifyProgress(i + 1, total);

                JSONObject summaryObj = resultsArray.getJSONObject(i);
                String detailPath = summaryObj.optString("url", "");
                if (detailPath.isEmpty()) continue;

                // Each monster has its details in another url we have to get, ex: "/api/2014/monsters/zombie"
                String detailJson = fetchUrl(API_BASE_URL + detailPath);
                if (detailJson == null) continue;

                // Convert JSON into a Monster object and insert it into the database
                Monster monster = parseMonster(new JSONObject(detailJson));
                if (monster != null)
                {
                    db.monsterDAO().insertMonster(monster);
                    fetchedMonsters.add(monster);
                }
            }

        } catch (IOException | JSONException e)
        {
            // Keeps the app from catching if there is a parsing issue
            Log.e("MonsterThread", "Error fetching monsters from API", e);
        }

        // Notifies listener when fetching is finished
        notifyComplete(fetchedMonsters);
    }

    /**
     * Performs the HTTP GET request and returns the response body as a String,
     * and null if the request fails
     */
    private String fetchUrl(String urlString) throws IOException {
        HttpURLConnection conn = null;
        BufferedReader br = null;
        try
        {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);  // Gives time to connect
            conn.setReadTimeout(10000);     // Gives time to read
            conn.connect();

            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) return null;

            InputStream is = conn.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));
            StringBuilder data = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                data.append(line);
            }
            return data.toString();
        } finally
        {
            // When we are done close the streams and connection
            if (br != null) {
                try {
                    br.close();
                } catch (IOException ignored) {
                }
            }
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    /**
     * This is what creates our Monster objects they are all going to have their
     * isCustom set to false because they are from the API
     */
    private Monster parseMonster(JSONObject obj) {
        String name = obj.optString("name", "Unknown");

        String armorClass = "";
        JSONArray acArray = obj.optJSONArray("armor_class");
        if (acArray != null && acArray.length() > 0) {
            armorClass = String.valueOf(acArray.optJSONObject(0).optInt("value", 0));
        }

        String hp = String.valueOf(obj.optInt("hit_points", 0));

        // Extract saving throw proficiencies from the combined "proficiencies" array
        StringBuilder savesBuilder = new StringBuilder();
        String profBonus = "+" + obj.optInt("proficiency_bonus", 2);
        JSONArray profs = obj.optJSONArray("proficiencies");
        if (profs != null) {
            for (int i = 0; i < profs.length(); i++) {
                JSONObject p = profs.optJSONObject(i);
                if (p == null) continue;
                JSONObject profInfo = p.optJSONObject("proficiency");
                String pName = profInfo != null ? profInfo.optString("name", "") : "";
                int val = p.optInt("value", 0);
                if (pName.startsWith("Saving Throw")) {
                    if (savesBuilder.length() > 0) savesBuilder.append(", ");
                    savesBuilder.append(pName.replace("Saving Throw: ", "")).append(" +").append(val);
                }
            }
        }

        // Format immunities, languages, CR, traits, actions, and summary description
        String dmgImun = joinJsonStringArray(obj.optJSONArray("damage_immunities"));
        String conImun = joinConditionArray(obj.optJSONArray("condition_immunities"));
        String language = obj.optString("languages", "None");
        String challenge = String.valueOf(obj.optDouble("challenge_rating", 0));
        String traits = joinNamedDescriptions(obj.optJSONArray("special_abilities"));
        String actions = joinNamedDescriptions(obj.optJSONArray("actions"));

        String size = obj.optString("size", "");
        String type = obj.optString("type", "");
        String alignment = obj.optString("alignment", "");
        String description = (size + " " + type + ", " + alignment).trim();

        // Order matters for the creation of a Monster object
        String[] data = new String[]{
                name,
                armorClass,
                hp,
                savesBuilder.toString(),
                dmgImun,
                conImun,
                language,
                challenge,
                profBonus,
                traits,
                actions,
                description
        };

        return new Monster(false, data);
    }

    /** Joins a JSON array of plain strings with commas, or returns "None" if empty. */
    private String joinJsonStringArray(JSONArray arr) {
        if (arr == null || arr.length() == 0) return "None";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(arr.optString(i, ""));
        }
        return sb.toString();
    }

    /** Joins the "name" field from an array of condition objects with commas. */
    private String joinConditionArray(JSONArray arr) {
        if (arr == null || arr.length() == 0) return "None";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject item = arr.optJSONObject(i);
            if (item == null) continue;
            if (sb.length() > 0) sb.append(", ");
            sb.append(item.optString("name", ""));
        }
        return sb.length() > 0 ? sb.toString() : "None";
    }

    /** Formats traits/actions objects ("name" + "desc") into readable multi-line text. */
    private String joinNamedDescriptions(JSONArray arr) {
        if (arr == null || arr.length() == 0) return "None";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject item = arr.optJSONObject(i);
            if (item == null) continue;
            if (sb.length() > 0) sb.append("\n");
            sb.append(item.optString("name", "")).append(": ").append(item.optString("desc", ""));
        }
        return sb.toString();
    }

    /** Safely delivers progress updates to the registered listener. -T     */
    private void notifyProgress(int current, int total) {
        if (listener != null) {
            listener.onProgressUpdate(current, total);
        }
    }

    /** Safely delivers the final list of fetched monsters to the registered listener. -T */
    private void notifyComplete(List<Monster> monsters) {
        if (listener != null) {
            listener.onMonstersLoaded(monsters);
        }
    }
}