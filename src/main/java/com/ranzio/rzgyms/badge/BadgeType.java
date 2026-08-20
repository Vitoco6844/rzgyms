package com.ranzio.rzgyms.badge;

public enum BadgeType {
    GYM("Gym Badge", "Medalla de Gimnasio"),
    LEAGUE_NETHER("Nether Champion", "Campeón del Nether"),
    LEAGUE_END("End Champion", "Campeón del End"),
    LEAGUE_DISTORTION("Distortion Champion", "Campeón Distorsión");

    private final String englishName;
    private final String spanishName;

    BadgeType(String englishName, String spanishName) {
        this.englishName = englishName;
        this.spanishName = spanishName;
    }

    public String getEnglishName() {
        return englishName;
    }

    public String getSpanishName() {
        return spanishName;
    }
}