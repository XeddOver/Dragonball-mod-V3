package dev.ultimateblock.dbz;


/** Transformaciones por raza. La forma 0 es la base. */
public final class Forms {
    private Forms() {}

    public static final int[] LEVEL = {1, 3, 6, 10};

    public static String[] of(String race) {
        return switch (race) {
            case "saiyan" -> new String[] {"Super Saiyan", "Super Saiyan 2", "Super Saiyan Blue", "Ultra Instinto"};
            case "humano" -> new String[] {"Concentración", "Potencial Desbloqueado", "Poder Máximo", "Espíritu Libre"};
            case "namekiano" -> new String[] {"Poder Desatado", "Forma Gigante", "Potencial Namek", "Orange"};
            case "majin" -> new String[] {"Forma Maligna", "Potencial Liberado", "Súper Majin", "Majin Puro"};
            case "freezer" -> new String[] {"Segunda Forma", "Forma Final", "Golden", "Black"};
            case "androide" -> new String[] {"Sobrecarga", "Modo Combate", "Núcleo Infinito", "Súper Androide"};
            case "kaioshin" -> new String[] {"Aura Divina", "Fusión Sagrada", "Poder Supremo", "Dios Creador"};
            case "demonio" -> new String[] {"Forma Demonio", "Rey Demonio", "Oscuridad", "Ultra Ego"};
            default -> new String[0];
        };
    }

    public static int color(String race, int form) {
        int[] c = switch (race) {
            case "saiyan" -> new int[] {0xFFC820, 0xFFE860, 0x30C0FF, 0xE8F0FF};
            case "humano" -> new int[] {0xE0E0FF, 0xA0D0FF, 0xFF6030, 0x80FFFF};
            case "namekiano" -> new int[] {0x60E060, 0x30C040, 0xB0FF60, 0xFF9020};
            case "majin" -> new int[] {0xD02080, 0xFF70C0, 0xFF40A0, 0xFFB0E0};
            case "freezer" -> new int[] {0xC060FF, 0x9030E0, 0xFFD020, 0x503070};
            case "androide" -> new int[] {0x40D0FF, 0x20FFC0, 0x60FF60, 0xFFFFFF};
            case "kaioshin" -> new int[] {0xC090FF, 0xFF90E0, 0xFFD0F0, 0xFFF0A0};
            default -> new int[] {0xC01830, 0x801060, 0x400880, 0x9020D0};
        };
        return c[Math.max(1, Math.min(4, form)) - 1];
    }
}
