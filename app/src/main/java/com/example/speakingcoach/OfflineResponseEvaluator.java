package com.example.speakingcoach;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class OfflineResponseEvaluator {
    static final class Result {
        final int score;
        final int wordCount;
        final List<String> feedback;
        Result(int score, int wordCount, List<String> feedback) {
            this.score = score; this.wordCount = wordCount; this.feedback = feedback;
        }
    }

    private static final Set<String> STOP = new HashSet<>(Arrays.asList(
            "the","a","an","and","or","but","if","to","of","in","on","at","for","from","with","by","is","are","was","were","be","been","being","am","i","you","he","she","it","we","they","my","your","his","her","our","their","this","that","these","those","what","when","where","why","how","do","does","did","can","could","would","should","will","have","has","had","as","because","so","than","then","there","here","about","into","very","just","also","more","most","one","two","three"
    ));

    private OfflineResponseEvaluator() { }

    static Result evaluate(String response, String prompt, String targetPhrase) {
        String text = response == null ? "" : response.trim();
        String lower = text.toLowerCase(Locale.US);
        String[] words = lower.isEmpty() ? new String[0] : lower.split("[^a-z']+");
        int count = 0;
        Set<String> unique = new HashSet<>();
        for (String word : words) if (!word.isEmpty()) { count++; unique.add(word); }
        List<String> feedback = new ArrayList<>();
        int score = 0;

        if (count >= 15) { score += 25; feedback.add("پاسخت از نظر طول و بسط ایده مناسب است."); }
        else if (count >= 8) { score += 18; feedback.add("پاسخ قابل قبول است؛ با یک مثال یا توضیح بیشتر آن را گسترش بده."); }
        else if (count >= 4) { score += 10; feedback.add("پاسخ کوتاه است؛ نظر، دلیل و یک مثال اضافه کن."); }
        else { score += 4; feedback.add("پاسخ خیلی کوتاه است؛ چند جمله کامل بنویس یا بیان کن."); }

        Set<String> promptWords = keywords(prompt);
        int matched = 0;
        for (String w : promptWords) if (unique.contains(w)) matched++;
        int relevance = promptWords.isEmpty() ? 12 : Math.min(25, Math.round(25f * matched / Math.max(1, Math.min(5, promptWords.size()))));
        score += relevance;
        if (relevance >= 15) feedback.add("چند واژه مرتبط با موضوع سؤال در پاسخ دیده می‌شود.");
        else feedback.add("مستقیم‌تر به موضوع سؤال پاسخ بده و از واژه‌های کلیدی آن استفاده کن.");

        float lexicalRatio = count == 0 ? 0f : unique.size() / (float) count;
        if (lexicalRatio >= 0.65f && count >= 8) { score += 20; feedback.add("تنوع واژگان پاسخ خوب است."); }
        else if (lexicalRatio >= 0.45f) score += 14;
        else score += 8;

        if (text.length() > 0 && Character.isUpperCase(text.charAt(0))) score += 8;
        else feedback.add("جمله را با حرف بزرگ شروع کن.");
        if (text.matches("(?s).*?[.!?].*")) score += 7;
        else feedback.add("در پایان جمله‌ها از نقطه یا علامت سؤال استفاده کن.");

        List<String> issues = detectCommonErrors(lower);
        int grammarScore = Math.max(0, 20 - issues.size() * 5);
        score += grammarScore;
        feedback.addAll(issues);
        if (issues.isEmpty()) feedback.add("در بررسی قواعد ساده، خطای پرتکرار شناخته‌شده‌ای پیدا نشد؛ این به معنی تأیید کامل گرامر نیست.");

        if (targetPhrase != null && !targetPhrase.trim().isEmpty()) {
            String first = targetPhrase.toLowerCase(Locale.US).replace("...", "").trim();
            String firstWord = first.split("\\s+")[0];
            if (lower.contains(firstWord)) feedback.add("از عبارت هدف درس استفاده کرده‌ای؛ تلاش کن آن را در جمله کامل به‌کار ببری.");
        }
        score = Math.max(0, Math.min(100, score));
        return new Result(score, count, feedback);
    }

    private static Set<String> keywords(String value) {
        Set<String> out = new HashSet<>();
        if (value == null) return out;
        Matcher m = Pattern.compile("[a-zA-Z']{3,}").matcher(value.toLowerCase(Locale.US));
        while (m.find()) if (!STOP.contains(m.group())) out.add(m.group());
        return out;
    }

    private static List<String> detectCommonErrors(String text) {
        List<String> issues = new ArrayList<>();
        if (text.matches("(?s).*\\bi am agree\\b.*")) issues.add("به‌جای ‘I am agree’ بگو ‘I agree’. ");
        if (text.matches("(?s).*\\bhe go\\b.*") || text.matches("(?s).*\\bshe go\\b.*")) issues.add("در حال ساده برای he/she/it معمولاً به فعل s اضافه می‌شود: goes.");
        if (text.matches("(?s).*\\b(he|she) have\\b.*")) issues.add("برای he/she از has استفاده کن، نه have.");
        if (text.matches("(?s).*\\bdidn't went\\b.*") || text.matches("(?s).*\\bdid not went\\b.*")) issues.add("بعد از didn’t از شکل ساده فعل استفاده کن: didn’t go.");
        if (text.matches("(?s).*\\bmore better\\b.*")) issues.add("از ‘better’ به‌تنهایی استفاده کن؛ ‘more better’ نادرست است.");
        if (text.matches("(?s).*\\binformations\\b.*")) issues.add("information غیرقابل‌شمارش است و معمولاً جمع بسته نمی‌شود.");
        if (text.matches("(?s).*\\bpeople is\\b.*")) issues.add("people جمع است؛ از ‘people are’ استفاده کن.");
        if (text.matches("(?s).*\\bi have went\\b.*")) issues.add("بعد از have از قسمت سوم فعل استفاده کن: ‘I have gone’. ");
        if (text.matches("(?s).*\\bdoesn't goes\\b.*")) issues.add("بعد از doesn’t از شکل ساده فعل استفاده کن: ‘doesn’t go’. ");
        return issues;
    }
}
