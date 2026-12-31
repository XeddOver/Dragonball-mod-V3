package dev.ultimateblock.dbz.client;

import dev.ultimateblock.dbz.ActionPayload;
import dev.ultimateblock.dbz.DbzMod;
import dev.ultimateblock.dbz.Forms;
import dev.ultimateblock.dbz.Race;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Selección de raza: lista, ficha, confirmación y cierre cuando el servidor confirma. */
public class RaceScreen extends Screen {
    private static final int TIMEOUT = 100;
    private Race selected = Race.SAIYAN;
    private boolean confirming;
    private int waiting;
    private String error = "";

    public RaceScreen() { super(Component.literal("Elige tu raza")); }

    private int left() { return width / 2 - 155; }
    private int top() { return Math.max(4, height / 2 - 110); }

    @Override
    protected void init() {
        int x = left(), y = top() + 24;
        if (waiting > 0) return;
        if (confirming) {
            button("Confirmar", x + 110, y + 166, 95, () -> {
                waiting = 1;
                error = "";
                ClientPacketDistributor.sendToServer(new ActionPayload(0, selected.ordinal()));
                rebuildWidgets();
            });
            button("Volver", x + 211, y + 166, 95, () -> { confirming = false; rebuildWidgets(); });
            return;
        }
        for (Race race : Race.values()) {
            button(RaceInfo.of(race).nombre(), x, y + race.ordinal() * 21, 100, () -> {
                selected = race;
                error = "";
            });
        }
        button("Elegir esta raza", x + 150, y + 166, 120, () -> { confirming = true; rebuildWidgets(); });
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, 18).build());
    }

    @Override
    public void tick() {
        if (minecraft.player.getData(DbzMod.PLAYER_DATA).hasRace()) {
            onClose();
        } else if (waiting > 0 && ++waiting > TIMEOUT) {
            waiting = 0;
            confirming = false;
            error = "Sin respuesta del servidor. Comprueba con /dbz stats";
            rebuildWidgets();
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        RaceInfo info = RaceInfo.of(selected);
        int x = left() + 108, y = top() + 24;
        g.drawCenteredString(font, "ELIGE TU RAZA", width / 2, top() + 8, 0xFFFFB020);
        g.fill(x, y, x + 202, y + 162, 0xE0101420);
        g.fill(x, y, x + 202, y + 3, info.color());
        // Emblema: esfera con el color de la raza
        for (int dy = -14; dy <= 14; dy++) {
            int half = (int) Math.sqrt(14 * 14 - dy * dy);
            g.fill(x + 24 - half, y + 26 + dy, x + 24 + half, y + 27 + dy, info.color());
        }
        g.drawCenteredString(font, info.nombre().substring(0, 1), x + 24, y + 22, 0xFF101420);
        g.drawString(font, info.nombre(), x + 46, y + 12, info.color());
        int line = y + 24;
        for (var part : font.split(Component.literal(info.descripcion()), 150)) {
            g.drawString(font, part, x + 46, line, 0xFFD0D0D8);
            line += 10;
        }
        g.drawString(font, "+ " + info.ventaja(), x + 8, y + 48, 0xFF80FF80);
        g.drawString(font, "- " + info.desventaja(), x + 8, y + 59, 0xFFFF8080);
        String[] names = {"Fuerza", "Defensa", "Resist.", "Velocidad"};
        int[] values = {selected.fuerza, selected.defensa, selected.resistencia, selected.velocidad};
        for (int i = 0; i < 4; i++) {
            int row = y + 74 + i * 11;
            g.drawString(font, names[i], x + 8, row, 0xFFFFFFFF);
            g.fill(x + 70, row + 1, x + 170, row + 7, 0xFF202838);
            g.fill(x + 70, row + 1, x + 70 + values[i] * 10, row + 7, info.color());
            g.drawString(font, String.valueOf(values[i]), x + 178, row, 0xFFFFFFFF);
        }
        g.drawString(font, "Transformaciones:", x + 8, y + 120, 0xFFFFD060);
        String[] forms = Forms.of(selected.id());
        for (int i = 0; i < forms.length; i++) {
            g.drawString(font, forms[i], x + 8 + (i % 2) * 98, y + 132 + (i / 2) * 11,
                    0xFF000000 | Forms.color(selected.id(), i + 1));
        }
        if (confirming) {
            String text = waiting > 0 ? "Guardando..." : "¿Ser " + info.nombre() + "? No se puede cambiar.";
            g.drawCenteredString(font, text, width / 2, y + 190, 0xFFFFFFFF);
        } else if (!error.isEmpty()) {
            g.drawCenteredString(font, error, width / 2, y + 190, 0xFFFF8080);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
