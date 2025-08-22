package org.example.utils;

public record Pair<F, S>(F first, S second) {

    @Override
    public String toString() {
        return "(" + first + ", " + second + ")";
    }
}