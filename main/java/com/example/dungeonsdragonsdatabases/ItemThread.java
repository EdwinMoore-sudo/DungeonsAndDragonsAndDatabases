package com.example.dungeonsdragonsdatabases;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ItemThread extends Thread
{
    private static final String TAG = "ItemThread";
    private static final String ITEMS_LIST_URL = "https://www.dnd5eapi.co/api/2014/magic-items";
    private static final String API_BASE_URL = "https://www.dnd5eapi.co";

    public interface OnItemsLoadedListener
    {
        void onProgressUpdate(int current, int total);
        void onItemsLoaded(List<Item> items);
    }

    private final Context appContext;
    private final OnItemsLoadedListener listener;

    public ItemThread(Context context, OnItemsLoadedListener listener)
    {
        this.appContext = context.getApplicationContext();
        this.listener = listener;
    }

    @Override
    public void run()
    {
        List<Item> loadedItems = new ArrayList<>();

        try {
            String listJson = fetchUrl(ITEMS_LIST_URL);
            if (listJson == null)
            {
                notifyComplete(loadedItems);
                return;
            }

            JSONObject rootObject = new JSONObject(listJson);
            JSONArray resultsArray = rootObject.getJSONArray("results");
            int apiCount = rootObject.optInt("count", resultsArray.length());
            int total = Math.min(resultsArray.length(), apiCount);


            DDHandlingDatabase db = DDHandlingDatabase.getInstance(appContext);

            for(int i = 0; i < total; i ++)
            {
                // Reports the progress of the download, user sees (1 of 334) and so on
                notifyProgress(i + 1, total);

                JSONObject itemObj = resultsArray.getJSONObject(i);
                String detailUrl = API_BASE_URL + itemObj.getString("url");

                Item item = parseItem(fetchUrl(detailUrl));
                if( item != null)
                {
                    db.itemDAO().insertItem(item);
                    loadedItems.add(item);
                }

                if(listener != null) {
                    listener.onProgressUpdate(i + 1, total);
                }
            }
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Error fetching magic items from API", e);
        }

        notifyComplete(loadedItems);
    }

    private String fetchUrl(String urlString) throws IOException
    {
        HttpURLConnection connection = null;
        BufferedReader reader = null;
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);

            int responseCode = connection.getResponseCode();
            if(responseCode != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + responseCode + " for " + urlString);
            }

            reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while((line = reader.readLine()) != null) sb.append(line);
            return sb.toString();
        } finally {
            if(reader != null)
            {
                try {
                    reader.close();
                } catch (IOException ignored) {}
            }
            if(connection != null) connection.disconnect();
        }
    }

    private Item parseItem(String jsonString)
    {
        try {
            JSONObject obj = new JSONObject(jsonString);

            String name = obj.optString("name", "Unkown Item");

            JSONObject categoryObj = obj.optJSONObject("equipment_category");
            String cat = (categoryObj != null) ? categoryObj.optString("name", "") : "";

            JSONObject rarityObj = obj.optJSONObject("rarity");
            String rarity = (rarityObj != null) ? rarityObj.optString("name", "") : "";

            String desc = joinJsonArray(obj.optJSONArray("desc"), "\n");

            return new Item(false, new String[]{name, cat, rarity, desc});
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing item JSON", e);
            return null;
        }
    }

    private String joinJsonArray(JSONArray array, String delimeter)
    {
        if(array == null || array.length() == 0) return "";
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < array.length(); i++)
        {
            if(i > 0) sb.append(delimeter);
            sb.append(array.optString(i, ""));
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
    private void notifyComplete(List<Item> items) {
        if (listener != null) {
            listener.onItemsLoaded(items);
        }
    }
}
