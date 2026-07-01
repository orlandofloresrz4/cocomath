package com.example.cocomath.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class DistractorGenerator {

    private static final Random RANDOM = new Random();

    public static List<String> generarOpciones(String correcta) {
        if (correcta == null || correcta.trim().isEmpty()) {
            return listaDefault();
        }
        String c = correcta.trim();

        try {
            return generateNumericOptions(Integer.parseInt(c));
        } catch (NumberFormatException e) {
            return generateExpressionOptions(c);
        }
    }

    private static List<String> generateNumericOptions(int num) {
        Set<String> opts = new HashSet<>();
        opts.add(String.valueOf(num));
        opts.add(String.valueOf(num + 1));
        opts.add(String.valueOf(num - 1));
        opts.add(String.valueOf(num + 2));
        opts.add(String.valueOf(num - 2));
        opts.add(String.valueOf(num + (num > 0 ? -num/2 : 1)));
        opts.add(String.valueOf(num * 2));
        if (num % 2 == 0 && num != 0) opts.add(String.valueOf(num / 2));
        if (num != 0) opts.add(String.valueOf(-num));

        List<String> result = new ArrayList<>(opts);
        Collections.shuffle(result);
        while (result.size() > 4) result.remove(result.size() - 1);
        return result;
    }

    private static List<String> generateExpressionOptions(String expr) {
        Set<String> opts = new HashSet<>();
        opts.add(expr);

        String flipped = flipAllSigns(expr);
        if (!flipped.equals(expr)) opts.add(flipped);

        String flippedFirst = flipFirstSign(expr);
        if (!flippedFirst.equals(expr)) opts.add(flippedFirst);

        String numBumped = bumpNumbers(expr);
        if (!numBumped.equals(expr)) opts.add(numBumped);

        if (expr.contains("(")) {
            String expanded = expandPartial(expr);
            if (!expanded.equals(expr)) opts.add(expanded);

            String wrongParen = swapParenOrder(expr);
            if (!wrongParen.equals(expr)) opts.add(wrongParen);
        }

        if (expr.contains("²")) {
            opts.add(expr.replace("²", ""));
            opts.add("(" + expr.replace("²", "") + ")");
        }

        opts.add("(" + expr.replace("(", "").replace(")", "").replace("²", "") + ")");

        List<String> result = new ArrayList<>(opts);
        Collections.shuffle(result);

        Set<String> deduped = new HashSet<>();
        List<String> finalList = new ArrayList<>();
        for (String s : result) {
            if (deduped.add(s)) {
                finalList.add(s);
            }
        }

        while (finalList.size() > 4) finalList.remove(finalList.size() - 1);
        while (finalList.size() < 4) {
            String fb = String.valueOf(RANDOM.nextInt(20));
            if (!finalList.contains(fb)) finalList.add(fb);
        }

        return finalList;
    }

    private static String flipAllSigns(String expr) {
        StringBuilder sb = new StringBuilder();
        for (char c : expr.toCharArray()) {
            if (c == '+') sb.append('-');
            else if (c == '-') sb.append('+');
            else sb.append(c);
        }
        return sb.toString();
    }

    private static String flipFirstSign(String expr) {
        boolean flipped = false;
        StringBuilder sb = new StringBuilder();
        for (char c : expr.toCharArray()) {
            if (!flipped && (c == '+' || c == '-')) {
                sb.append(c == '+' ? '-' : '+');
                flipped = true;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String bumpNumbers(String expr) {
        StringBuilder sb = new StringBuilder();
        boolean changed = false;
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (Character.isDigit(c) && !changed) {
                int d = Character.getNumericValue(c);
                d = d >= 9 ? 0 : d + 1;
                sb.append(d);
                changed = true;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String expandPartial(String expr) {
        int firstClose = expr.indexOf(')');
        if (firstClose > 0 && firstClose < expr.length() - 1) {
            String after = expr.substring(firstClose + 1).trim();
            if (after.startsWith("(")) {
                return expr.substring(0, firstClose + 1) + "²";
            }
        }
        return expr;
    }

    private static String swapParenOrder(String expr) {
        String[] parts = expr.split("\\)\\s*\\(");
        if (parts.length == 2) {
            return "(" + parts[1].trim() + ")(" + parts[0].trim() + ")";
        }
        return expr;
    }

    private static List<String> listaDefault() {
        List<String> list = new ArrayList<>();
        list.add("1");
        list.add("2");
        list.add("3");
        list.add("4");
        return list;
    }
}
