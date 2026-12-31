package dev.ultimateblock.dbz.client;

import dev.ultimateblock.dbz.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Menú RPG principal. Se actualiza en tiempo real con los datos del servidor. */
public class CharacterScreen extends Screen {
    private static final String[] TABS = {"Estado", "Poderes", "Misión", "Aspecto"};
    private static int page;
    private Object shown;

    public CharacterScreen() { super(Component.literal("Menú RPG")); }

    private int left() { return width / 2 - 155; }
    private int top() { return Math.max(4, height / 2 - 105); }

    @Override
    protected void init() {
        PlayerData d = data();
        shown = state();
        for (int i = 0; i < TABS.length; i++) {
            int target = i;
            Button tab = button(TABS[i], left() + 4 + i * 76, top() + 20, 72, () -> { page = target; rebuildWidgets(); });
            tab.active = page != i;
        }
        if (page == 0 && d.puntos() > 0) {
            for (int i = 0; i < 4; i++) {
                int stat = i;
                button("+", left() + 286, top() + 109 + i * 22, 18, () -> send(2, stat));
            }
        } else if (page == 3) {
            Look look = minecraft.player.getData(DbzMod.LOOK);
            String[] labels = {"Peinado: " + Look.HAIRS[look.hair()], "Color de pelo: " + (look.hairColor() + 1),
                    "Color de aura: " + (look.aura() + 1)};
            for (int i = 0; i < 3; i++) {
                int part = i;
                button(labels[i], left() + 8, top() + 56 + i * 24, 140, () -> send(1, part));
            }
        }
    }

    private Button button(String label, int x, int y, int w, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, 18).build());
    }

    private static void send(int action, int value) {
        ClientPacketDistributor.sendToServer(new ActionPayload(action, value));
    }

    private PlayerData data() {
        return minecraft.player.getData(DbzMod.PLAYER_DATA);
    }

    /** Solo lo que cambia los botones; el Ki y la misión se leen en cada fotograma. */
    private Object state() {
        return java.util.List.of(data(), minecraft.player.getData(DbzMod.LOOK));
    }

    @Override
    public void tick() {
        if (!state().equals(shown)) rebuildWidgets();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        PlayerData d = data();
        if (!d.hasRace()) return;
        RaceInfo race = RaceInfo.of(Race.valueOf(d.raza().toUpperCase(java.util.Locale.ROOT)));
        Combat c = minecraft.player.getData(DbzMod.COMBAT);
        int x = left(), y = top();
        g.fill(x, y, x + 310, y + 210, 0xE0101420);
        g.fill(x, y, x + 310, y + 3, race.color());
        g.drawString(font, race.nombre() + "  ·  Nivel " + d.nivel(), x + 8, y + 8, race.color());
        String power = "Poder " + d.power() * (1 + c.form());
        g.drawString(font, power, x + 302 - font.width(power), y + 8, 0xFFFFFFFF);
        if (page == 0) {
            bar(g, x + 8, y + 46, "Experiencia " + d.xp() + "/" + Progression.xpForNext(d.nivel()),
                    d.xp() / (float) Progression.xpForNext(d.nivel()), 0xFF40C060);
            bar(g, x + 8, y + 68, "Ki " + c.ki() + "/" + Combat.MAX_KI, c.ki() / (float) Combat.MAX_KI, 0xFF2080E0);
            g.drawString(font, "Puntos disponibles: " + d.puntos(), x + 8, y + 94, 0xFF80FF80);
            String[] names = {"Fuerza", "Defensa", "Resistencia", "Velocidad"};
            int[] values = {d.fuerza(), d.defensa(), d.resistencia(), d.velocidad()};
            // Mismas fórmulas que StatEffects
            String[] effects = {
                    String.format("+%.1f daño", d.fuerza() * 0.15),
                    String.format("+%.1f armadura", Math.min(20, d.defensa() * 0.2)),
                    String.format("+%.1f corazones", d.resistencia() * 0.25),
                    String.format("+%.0f%% movimiento", Math.min(1.0, d.velocidad() * 0.005) * 100)};
            for (int i = 0; i < 4; i++) {
                int row = y + 114 + i * 22;
                g.drawString(font, names[i], x + 8, row, 0xFFFFFFFF);
                g.drawString(font, String.valueOf(values[i]), x + 90, row, race.color());
                g.drawString(font, effects[i], x + 130, row, 0xFFB0B8C8);
            }
        } else if (page == 1) {
            g.drawString(font, "Transformaciones (G)", x + 8, y + 46, 0xFFFFD060);
            String[] forms = Forms.of(d.raza());
            for (int i = 0; i < forms.length; i++) {
                boolean open = d.nivel() >= Forms.LEVEL[i];
                g.drawString(font, forms[i], x + 8, y + 60 + i * 12,
                        open ? 0xFF000000 | Forms.color(d.raza(), i + 1) : 0xFF707078);
                g.drawString(font, open ? "Desbloqueada" : "Nivel " + Forms.LEVEL[i], x + 210, y + 60 + i * 12,
                        open ? 0xFF80FF80 : 0xFF707078);
            }
            g.drawString(font, "Técnicas (Alt + rueda, R)", x + 8, y + 114, 0xFFFFD060);
            for (int i = 0; i < Tech.ALL.length; i++) {
                g.drawString(font, Tech.ALL[i].name() + " (" + Tech.ALL[i].cost() + ")",
                        x + 8 + (i % 2) * 150, y + 128 + (i / 2) * 12, 0xFF000000 | Tech.ALL[i].color());
            }
            g.drawString(font, "Habilidad: Vuelo (H)", x + 8, y + 184, 0xFFFFFFFF);
        } else if (page == 2) {
            Quest q = minecraft.player.getData(DbzMod.QUEST);
            int goal = Quest.GOALS[q.slot()];
            g.drawString(font, "Misión activa", x + 8, y + 50, 0xFFFFD060);
            bar(g, x + 8, y + 66, Quest.NAMES[q.slot()] + "  " + q.progress() + "/" + goal,
                    q.progress() / (float) goal, 0xFFE09020);
            g.drawString(font, "Recompensa: 200 XP y 3 semillas", x + 8, y + 92, 0xFFFFFFFF);
            g.drawString(font, q.done() ? "¡Completada! Habla con un maestro." : "En curso",
                    x + 8, y + 106, q.done() ? 0xFF80FF80 : 0xFFB0B8C8);
        } else {
            Look look = minecraft.player.getData(DbzMod.LOOK);
            g.fill(x + 152, y + 80, x + 170, y + 98, 0xFF000000 | Look.COLORS[look.hairColor()]);
            g.fill(x + 152, y + 104, x + 170, y + 122, 0xFF000000 | Look.AURAS[look.aura()]);
        }
    }

    private void bar(GuiGraphics g, int x, int y, String label, float value, int color) {
        g.drawString(font, label, x, y, 0xFFFFFFFF);
        g.fill(x, y + 11, x + 294, y + 17, 0xFF05070C);
        g.fill(x, y + 11, x + (int) (294 * Math.max(0, Math.min(1, value))), y + 17, color);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        if (page == 3) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, left() + 190, top() + 44, left() + 300, top() + 200,
                    55, 0.0625f, mouseX, mouseY, minecraft.player);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
