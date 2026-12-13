package com.example.speakingcoach;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Small transparent offline concept lexicon; lexical evidence only, not a neural language model. */
final class TopicLexicon {
    private static final String[][][] CONCEPTS = {
        {
            {"routine", "daily", "weekday", "schedule", "timetable", "habit", "organise", "organize", "plan"},
            {"morning", "evening", "breakfast", "wake", "sleep", "commute", "school", "work", "study"},
            {"exercise", "workout", "walk", "gym", "rest", "relax", "healthy", "energy"},
            {"improve", "change", "goal", "manage", "balance", "productive", "time"}
        },
        {
            {"skill", "learn", "learning", "study", "course", "lesson", "class", "teacher", "education"},
            {"practice", "train", "repeat", "revise", "exercise", "homework", "feedback"},
            {"challenge", "difficult", "hard", "struggle", "problem", "obstacle", "mistake"},
            {"improve", "progress", "develop", "achieve", "confidence", "fluent", "goal"}
        },
        {
            {"trip", "travel", "journey", "vacation", "holiday", "visit", "destination", "tour"},
            {"city", "country", "village", "beach", "mountain", "museum", "island", "hotel"},
            {"culture", "tradition", "local", "food", "language", "people", "history", "custom"},
            {"experience", "memorable", "learn", "discover", "explore", "remember", "adventure"}
        },
        {
            {"team", "teamwork", "colleague", "coworker", "group", "partner", "member"},
            {"communicate", "communication", "listen", "discuss", "share", "explain", "feedback"},
            {"task", "project", "deadline", "responsibility", "role", "meeting", "work"},
            {"support", "cooperate", "collaborate", "contribute", "trust", "respect", "help"}
        },
        {
            {"technology", "tech", "device", "phone", "smartphone", "computer", "laptop", "tablet"},
            {"app", "software", "internet", "online", "digital", "platform", "website", "machine"},
            {"communication", "message", "connect", "information", "data", "share", "social"},
            {"change", "improve", "productivity", "privacy", "convenience", "problem", "useful", "impact"}
        }
    };

    private TopicLexicon() { }

    static int matchedConcepts(String answer, int scenario) {
        if (answer == null || scenario < 0 || scenario >= CONCEPTS.length) return 0;
        Set<String> tokens = new HashSet<>();
        for (String token : answer.toLowerCase(Locale.ROOT).split("[^a-z']+")) {
            if (!token.isEmpty()) {
                tokens.add(token);
                if (token.endsWith("s") && token.length() > 3) tokens.add(token.substring(0, token.length() - 1));
                if (token.endsWith("ed") && token.length() > 4) tokens.add(token.substring(0, token.length() - 2));
                if (token.endsWith("ing") && token.length() > 5) tokens.add(token.substring(0, token.length() - 3));
            }
        }
        int matched = 0;
        for (String[] concept : CONCEPTS[scenario]) {
            boolean found = false;
            for (String synonym : concept) {
                if (tokens.contains(synonym)) { found = true; break; }
            }
            if (found) matched++;
        }
        return matched;
    }
}
