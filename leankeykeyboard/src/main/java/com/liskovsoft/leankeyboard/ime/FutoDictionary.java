package com.liskovsoft.leankeyboard.ime;

import android.content.Context;
import android.util.Log;
import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.GZIPInputStream;

/**
 * Small read-only reader for FUTO's published combined-format wordlist.
 * The release workflow places the official en_US_wordlist.combined.gz in the
 * compact flavor assets. It is loaded once into memory; no network access is
 * needed while the keyboard is running.
 */
final class FutoDictionary {
    private static final String TAG = "FutoDictionary";
    private static final String ASSET = "dictionaries/en_US_wordlist.combined.gz";
    private final Context context;
    private final ExecutorService loader = Executors.newSingleThreadExecutor();
    private volatile NavigableMap<String, Integer> words = new TreeMap<>();
    private volatile boolean loaded;
    private final Runnable onLoaded;

    FutoDictionary(Context context, Runnable onLoaded) {
        this.context = context.getApplicationContext();
        this.onLoaded = onLoaded;
        loader.execute(this::load);
    }

    boolean isLoaded() {
        return loaded;
    }

    private void load() {
        TreeMap<String, Integer> parsed = new TreeMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new GZIPInputStream(context.getAssets().open(ASSET)), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.startsWith("word=")) continue;
                String[] fields = line.split(",");
                String word = null;
                int frequency = 0;
                boolean excluded = false;
                for (String field : fields) {
                    if (field.startsWith("word=")) {
                        word = field.substring(5).toLowerCase(Locale.US);
                    } else if (field.startsWith("f=")) {
                        try { frequency = Integer.parseInt(field.substring(2)); }
                        catch (NumberFormatException ignored) { frequency = 0; }
                    } else if (field.equals("not_a_word=true") || field.equals("f=0")) {
                        excluded = true;
                    }
                }
                if (!excluded && word != null && word.length() > 1
                        && word.matches("[a-z']+") && frequency > 0) {
                    parsed.put(word, frequency);
                }
            }
            words = parsed;
            loaded = true;
            Log.i(TAG, "Loaded " + parsed.size() + " FUTO English words");
            if (onLoaded != null) new Handler(Looper.getMainLooper()).post(onLoaded);
        } catch (Exception e) {
            Log.w(TAG, "FUTO wordlist unavailable; dictionary suggestions disabled", e);
            loaded = false;
        } finally {
            loader.shutdown();
        }
    }

    String correction(String input) {
        if (!loaded || input == null) return null;
        String word = input.toLowerCase(Locale.US).replaceAll("[^a-z']", "");
        if (word.length() < 3 || words.containsKey(word)) return null;
        int maxDistance = word.length() >= 8 ? 2 : 1;
        String best = null;
        int bestFrequency = -1;
        int secondFrequency = -1;
        for (Map.Entry<String, Integer> entry : words.entrySet()) {
            String candidate = entry.getKey();
            if (Math.abs(candidate.length() - word.length()) > maxDistance) continue;
            if (distanceAtMost(word, candidate, maxDistance) > maxDistance) continue;
            int frequency = entry.getValue();
            if (frequency > bestFrequency) {
                secondFrequency = bestFrequency;
                bestFrequency = frequency;
                best = candidate;
            } else if (frequency > secondFrequency) {
                secondFrequency = frequency;
            }
        }
        return bestFrequency >= 180 && bestFrequency - secondFrequency >= 12 ? best : null;
    }

    List<String> suggest(String input, int limit) {
        ArrayList<String> result = new ArrayList<>();
        NavigableMap<String, Integer> dictionary = words;
        if (!loaded || input == null) return result;
        String word = input.toLowerCase(Locale.US).replaceAll("[^a-z']", "");
        if (word.length() < 2) return result;

        ArrayList<Map.Entry<String, Integer>> matches = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : dictionary.tailMap(word, true).entrySet()) {
            if (!entry.getKey().startsWith(word)) break;
            if (!entry.getKey().equals(word)) matches.add(entry);
            if (matches.size() >= limit * 8) break;
        }

        // If no prefix match exists, offer close dictionary spellings as corrections.
        if (matches.isEmpty() && word.length() >= 4) {
            int maxDistance = word.length() >= 8 ? 2 : 1;
            for (Map.Entry<String, Integer> entry : dictionary.entrySet()) {
                String candidate = entry.getKey();
                if (Math.abs(candidate.length() - word.length()) > maxDistance) continue;
                if (distanceAtMost(word, candidate, maxDistance) <= maxDistance) {
                    matches.add(entry);
                }
            }
        }

        matches.sort(Comparator.<Map.Entry<String, Integer>>comparingInt(Map.Entry::getValue)
                .reversed().thenComparing(Map.Entry::getKey));
        for (int i = 0; i < matches.size() && i < limit; i++) {
            result.add(matches.get(i).getKey());
        }
        return result;
    }

    private static int distanceAtMost(String a, String b, int max) {
        if (Math.abs(a.length() - b.length()) > max) return max + 1;
        int[] previous = new int[b.length() + 1];
        int[] current = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) previous[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            current[0] = i;
            int rowMin = current[0];
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                current[j] = Math.min(Math.min(current[j - 1] + 1,
                        previous[j] + 1), previous[j - 1] + cost);
                rowMin = Math.min(rowMin, current[j]);
            }
            if (rowMin > max) return max + 1;
            int[] swap = previous; previous = current; current = swap;
        }
        return previous[b.length()];
    }
}
