package com.example.expensetracker.adapter;

// Source: Claude (AI tool). Adapted by: <your name>. Changes: <what you changed>
// Picks an emoji icon from the category name. New names fall back to a tag icon.
public final class CategoryIcons {

    private CategoryIcons() {}

    public static String emojiFor(String name) {
        if (name == null) return "🏷️";
        String n = name.toLowerCase();
        if (n.contains("food") || n.contains("eat") || n.contains("dining")) return "🍔";
        if (n.contains("grocer")) return "🛒";
        if (n.contains("transport") || n.contains("travel") || n.contains("fuel")) return "🚌";
        if (n.contains("bill") || n.contains("rent") || n.contains("util")) return "🧾";
        if (n.contains("shop") || n.contains("cloth")) return "🛍️";
        if (n.contains("health") || n.contains("medic")) return "💊";
        if (n.contains("salary") || n.contains("income") || n.contains("wage")) return "💼";
        if (n.contains("edu") || n.contains("school") || n.contains("book")) return "📚";
        if (n.contains("entertain") || n.contains("movie") || n.contains("game")) return "🎬";
        if (n.contains("gift")) return "🎁";
        if (n.contains("saving")) return "🏦";
        if (n.contains("other")) return "💰";
        return "🏷️";
    }
}