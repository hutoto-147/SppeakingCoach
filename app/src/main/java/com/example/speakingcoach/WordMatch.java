package com.example.speakingcoach;
import java.util.Locale;
final class WordMatch {
    private static String[] words(String s){String t=s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9']+"," ").trim();return t.isEmpty()?new String[0]:t.split(" +");}
    static int percent(String expected,String heard){String[] a=words(expected),b=words(heard);if(a.length==0)return 0;int[] d=new int[b.length+1];for(int j=0;j<=b.length;j++)d[j]=j;for(int i=1;i<=a.length;i++){int prev=d[0];d[0]=i;for(int j=1;j<=b.length;j++){int old=d[j];d[j]=Math.min(Math.min(d[j]+1,d[j-1]+1),prev+(a[i-1].equals(b[j-1])?0:1));prev=old;}}return Math.max(0,Math.round(100f*(1f-d[b.length]/(float)a.length)));}
}
