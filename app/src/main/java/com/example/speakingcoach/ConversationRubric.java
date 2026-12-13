package com.example.speakingcoach;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Explainable offline speaking rubric with topic concepts and response-function checks. */
final class ConversationRubric {
    private static final String[] EXAMPLES = {
            "I usually plan my day in the morning, exercise after work, and try to sleep early.",
            "I am learning English. Speaking is challenging, but daily practice helps me improve.",
            "I visited a mountain village and learned about local traditions and food.",
            "I listen to my colleagues, share tasks fairly, and support the team when problems happen.",
            "My phone helps me communicate, organise my work, and find information quickly."
    };

    static OfflineResponseEvaluator.Result evaluate(String answer, String prompt, int scenario, int turn) {
        OfflineResponseEvaluator.Result base = OfflineResponseEvaluator.evaluate(answer, prompt, "");
        String lower = answer == null ? "" : answer.toLowerCase(Locale.ROOT);
        int concepts = TopicLexicon.matchedConcepts(lower, scenario);
        boolean reason = lower.matches("(?s).*\\b(because|since|so|therefore|as a result|the reason)\\b.*");
        boolean action = lower.matches("(?s).*\\b(will|would|could|can|plan|try|should|going to|intend)\\b.*");
        boolean example = lower.matches("(?s).*\\b(for example|for instance|such as|last year|yesterday|when i|once)\\b.*");
        boolean contrast = lower.matches("(?s).*\\b(however|although|but|on the other hand|while)\\b.*");
        List<String> notes = new ArrayList<>();

        int content = concepts >= 3 ? 36 : concepts == 2 ? 28 : concepts == 1 ? 17 : 0;
        if (concepts >= 3) notes.add("چند بُعد معنایی مرتبط با موضوع پاسخ دیده شد.");
        else if (concepts == 2) notes.add("پاسخ به موضوع نزدیک است؛ یک جزئیات یا بُعد دیگر اضافه کن.");
        else if (concepts == 1) notes.add("فقط یک گروه واژگانی مرتبط پیدا شد؛ موضوع را مستقیم‌تر توضیح بده.");
        else notes.add("ارتباط موضوعی با واژه‌نامه آفلاین تأیید نشد؛ ممکن است بیان درست اما متفاوت باشد. نمونه: " + EXAMPLES[Math.max(0, Math.min(4, scenario))]);

        String p = prompt == null ? "" : prompt.toLowerCase(Locale.ROOT);
        if (p.contains("why") || p.contains("reason") || p.contains("explain")) {
            if (reason) content += 18; else notes.add("برای کامل‌تر شدن پاسخ، دلیل خودت را روشن بیان کن.");
        } else if (p.contains("example") || p.contains("experience") || p.contains("describe")) {
            if (example) content += 18; else notes.add("یک تجربه یا مثال مشخص اضافه کن.");
        } else if (p.contains("would") || p.contains("next step") || p.contains("improve")) {
            if (action) content += 18; else notes.add("یک اقدام عملی یا راه‌حل پیشنهاد بده.");
        } else if (reason || example || action) content += 18;

        if (turn >= 2) {
            if (contrast) content += 7;
            else notes.add("اگر مناسب موضوع است، مزیت و محدودیت یا دو دیدگاه را مقایسه کن.");
        }
        if (lower.trim().equals(p.trim())) {
            content = 0;
            notes.add("تکرار خود سؤال، پاسخ مستقل محسوب نمی‌شود.");
        }
        notes.addAll(base.feedback);
        int score = Math.min(concepts == 0 ? 55 : 100, Math.round(base.score * 0.48f) + content);
        if (lower.trim().isEmpty() || lower.trim().equals(p.trim())) score = 0;
        else if (!lower.matches("(?s).*\\b(i|we|you|he|she|they|it|my|our|there|people|this|that)\\b.*")) {
            notes.add("فاعل یا ساختار جمله روشن نیست؛ فهرست واژه‌ها به‌تنهایی پاسخ کامل نیست.");
            score = Math.min(score, 65);
        }
        return new OfflineResponseEvaluator.Result(Math.max(0, score), base.wordCount, notes);
    }
}
