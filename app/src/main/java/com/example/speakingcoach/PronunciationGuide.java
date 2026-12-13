package com.example.speakingcoach;

import android.content.Context;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** CMUdict syllable and lexical-stress guide. It does not claim to measure the recorded acoustics. */
final class PronunciationGuide {
    static final class Entry {
        final String phonemes;
        final int syllables;
        final List<Integer> primaryStressSyllables;
        Entry(String phonemes, int syllables, List<Integer> stress) {
            this.phonemes = phonemes; this.syllables = syllables; this.primaryStressSyllables = stress;
        }
        String summary() {
            StringBuilder out = new StringBuilder("Phonemes: ").append(phonemes)
                    .append("\nSyllables: ").append(syllables);
            if (!primaryStressSyllables.isEmpty()) out.append("\nPrimary stress: syllable ").append(primaryStressSyllables.get(0));
            return out.toString();
        }
    }

    private PronunciationGuide() { }

    static Entry lookup(Context context, String input) {
        String target = input == null ? "" : input.trim().toLowerCase(Locale.US);
        if (target.isEmpty() || target.contains(" ")) return null;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                context.getAssets().open("cmudict.dict"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int split = line.indexOf(' ');
                if (split < 0) continue;
                String key = line.substring(0, split).replaceFirst("\\(\\d+\\)$", "");
                if (!key.equals(target)) continue;
                String phones = line.substring(split + 1).trim();
                String[] parts = phones.split("\\s+");
                int syllables = 0;
                List<Integer> stress = new ArrayList<>();
                for (String part : parts) {
                    if (part.matches(".*[012]$")) {
                        syllables++;
                        if (part.endsWith("1")) stress.add(syllables);
                    }
                }
                return new Entry(phones, syllables, stress);
            }
        } catch (Exception ignored) { }
        return null;
    }
}
