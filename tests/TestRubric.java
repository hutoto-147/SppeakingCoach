package com.example.speakingcoach;
class TestRubric {
    public static void main(String[] args) {
        String prompt = "Describe a memorable trip and explain what you learned from the experience.";
        int good = ConversationRubric.evaluate("I visited a city last year and learned about local traditions because I stayed with a family.", prompt, 2, 0).score;
        int bad = ConversationRubric.evaluate("Bananas are yellow and apples are red and I like eating oranges every day.", prompt, 2, 0).score;
        int synonym = ConversationRubric.evaluate("I spent my holiday in a coastal village and explored local customs.", prompt, 2, 0).score;
        if (good <= bad || synonym <= bad) throw new AssertionError("Topic-aware rubric failed: " + good + ", " + bad + ", " + synonym);
        if (ConversationRubric.evaluate(prompt, prompt, 2, 0).score != 0) throw new AssertionError("Copied prompt");
        if (ConversationRubric.evaluate("", prompt, 2, 0).score != 0) throw new AssertionError("Empty answer");
        System.out.println("Relevant=" + good + ", unrelated=" + bad + ", synonym-rich=" + synonym);
    }
}
