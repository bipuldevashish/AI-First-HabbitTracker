package com.bipuldevashish.habittracker.core.domain.habit

/** The icons a habit can have, in picker order. [id] is what gets stored, so never change it. */
enum class HabitIcon(val id: String) {
    RUN("run"),
    READ("read"),
    WATER("water"),
    MEDITATE("meditate"),
    SLEEP("sleep"),
    CODE("code"),
    MUSIC("music"),
    COOK("cook"),
    JOURNAL("journal"),
    GYM("gym"),
    YOGA("yoga"),
    WALK("walk"),
    CYCLE("cycle"),
    STUDY("study"),
    NO_PHONE("no_phone"),
    VITAMINS("vitamins"),
    LANGUAGE("language"),
    GRATITUDE("gratitude"),
    HEALTH("health"),
    ORGANIZE("organize")
}
