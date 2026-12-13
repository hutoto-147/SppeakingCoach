package com.example.speakingcoach;
import java.util.*;
final class ConversationRubric {
    private static final String[] TOPICS={"routine morning breakfast wake sleep school work study schedule time exercise habit weekday evening plan", "learn learning skill practice study class course teacher challenge improve difficult progress language coding", "trip travel journey visit city country flight train hotel beach mountain holiday vacation family experience", "team teamwork colleague group project communicate communication listen support cooperate share goal work", "technology phone internet computer app device online digital software screen information communication"};
    private static final String[] EXAMPLES={"I study before breakfast because I can concentrate better.","I am learning English, and remembering new words is difficult.","I visited a mountain village and learned about local traditions.","I listen to my colleagues and share tasks fairly.","My phone helps me communicate with friends and organise my day."};
    static OfflineResponseEvaluator.Result evaluate(String answer,String prompt,int scenario,int turn){
        OfflineResponseEvaluator.Result base=OfflineResponseEvaluator.evaluate(answer,prompt,"");
        String lower=answer.toLowerCase(Locale.ROOT);Set<String> words=new HashSet<>(Arrays.asList(lower.split("[^a-z']+")));
        int matches=0;for(String term:TOPICS[scenario].split(" "))if(words.contains(term)||words.contains(term+"s")||words.contains(term+"ing"))matches++;
        boolean reason=lower.matches("(?s).*\\b(because|since|so|therefore|as a result)\\b.*");
        boolean action=lower.matches("(?s).*\\b(will|would|could|can|plan|try|should|going to)\\b.*");
        boolean example=lower.matches("(?s).*\\b(for example|for instance|such as|last|yesterday|when)\\b.*");
        List<String> notes=new ArrayList<>();
        int content=matches>0?25:0;
        notes.add(matches>0?"واژگان مرتبط با سناریو پیدا شد؛ این نشانه ارتباط است نه اثبات معنای پاسخ.":"ارتباط موضوعی از واژه‌ها تشخیص داده نشد؛ ممکن است پاسخ درست با بیان متفاوت باشد. نمونه: "+EXAMPLES[scenario]);
        String p=prompt.toLowerCase(Locale.ROOT);
        if(p.contains("why")||p.contains("reason")){if(reason)content+=20;else notes.add("دلیل مشخصی با because یا since بیان کن.");}
        else if(p.contains("example")){if(example)content+=20;else notes.add("یک نمونه واقعی از تجربه‌ات اضافه کن.");}
        else if(p.contains("would")||p.contains("next step")){if(action)content+=20;else notes.add("یک اقدام مشخص یا راه‌حل جایگزین پیشنهاد کن.");}
        else {if(reason||action||example||matches>=2)content+=20;else notes.add("پاسخ را با یک جزئیات مشخص مرتبط با موضوع تکمیل کن.");}
        if(lower.trim().equals(p.trim())){content=0;notes.add("تکرار خود سؤال پاسخ محسوب نمی‌شود.");}
        notes.addAll(base.feedback);
        return new OfflineResponseEvaluator.Result(Math.min(matches==0?55:100,Math.round(base.score*.55f)+content),base.wordCount,notes);
    }
}
