package dev.ultimateblock.dbz.client;

import dev.ultimateblock.dbz.Race;

/** Textos y color de cada raza. Las ventajas salen de los atributos iniciales de Race. */
record RaceInfo(String nombre, String descripcion, String ventaja, String desventaja, int color) {
    static RaceInfo of(Race r) {
        return switch (r) {
            case SAIYAN -> new RaceInfo("Saiyan", "Pueblo guerrero que vive para combatir.",
                    "Fuerza alta", "Defensa baja", 0xFFFFC820);
            case HUMANO -> new RaceInfo("Humano", "Terrícolas disciplinados y versátiles.",
                    "Atributos equilibrados", "Sin especialidad", 0xFFE0C8A0);
            case NAMEKIANO -> new RaceInfo("Namekiano", "Sabios serenos del planeta Namek.",
                    "Resistencia muy alta", "Velocidad baja", 0xFF60E060);
            case MAJIN -> new RaceInfo("Majin", "Seres mágicos de cuerpo elástico.",
                    "Defensa y resistencia altas", "Velocidad mínima", 0xFFFF70C0);
            case FREEZER -> new RaceInfo("Raza de Freezer", "Linaje de conquistadores del espacio.",
                    "Fuerza y velocidad altas", "Resistencia muy baja", 0xFFB060FF);
            case ANDROIDE -> new RaceInfo("Androide", "Cuerpos reforzados con tecnología.",
                    "Defensa máxima", "Resistencia y velocidad bajas", 0xFF40D0FF);
            case KAIOSHIN -> new RaceInfo("Kaioshin", "Guardianes divinos del universo.",
                    "Velocidad máxima", "Fuerza mínima", 0xFFC090FF);
            case DEMONIO -> new RaceInfo("Demonio", "Criaturas del reino oscuro.",
                    "Fuerza máxima", "Defensa mínima", 0xFFE03048);
        };
    }
}
