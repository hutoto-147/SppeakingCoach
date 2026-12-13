package com.example.speakingcoach;
public class TestWordMatch {public static void main(String[] args){if(WordMatch.percent("Hello, world!","hello world")!=100||WordMatch.percent("one two three four","one three four")!=75||WordMatch.percent("hello","banana")!=0)throw new AssertionError();System.out.println("WordMatch passed");}}
