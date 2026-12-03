package com.comp2042.model;

/** Tells when poison coins may appear on the board. */
public enum PoisonRule {
    NONE,             // never
    WITH_OBSTACLES,   // only when obstacles exist
    ALWAYS            // at any time
}