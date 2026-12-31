package dev.ultimateblock.dbz.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ultimateblock.dbz.Combat;
import dev.ultimateblock.dbz.DbzMod;
import dev.ultimateblock.dbz.InputPayload;
import dev.ultimateblock.dbz.ActionPayload;
import dev.ultimateblock.dbz.Forms;
import dev.ultimateblock.dbz.PlayerData;
import dev.ultimateblock.dbz.Tech;
import net.neoforged.neoforge.client.event.InputEvent;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = DbzMod.MOD_ID, dist = Dist.CLIENT)
public final class DbzClient {
    private static final KeyMapping CHARGE = key("charge", InputConstants.KEY_V);
    private static final KeyMapping KAME = key("kamehameha", InputConstants.KEY_R);
    private static final KeyMapping TRANSFORM = key("transform", InputConstants.KEY_G);
    private static final KeyMapping FLY = key("fly", InputConstants.KEY_H);
    private static final KeyMapping MENU = key("menu", InputConstants.KEY_M);
    private static final KeyMapping SELECT = key("select", InputConstants.KEY_LALT);
    private static InputPayload last;
    /** Margen para que lleguen los datos del servidor antes de ofrecer la selección inicial. */
    private static int joinTicks;

    public DbzClient(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            e.register(CHARGE);
            e.register(KAME);
            e.register(TRANSFORM);
            e.register(FLY);
            e.register(MENU);
            e.register(SELECT);
        });
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(DbzMod.MOD_ID, "hud"), (g, delta) -> hud(g)));
        NeoForge.EVENT_BUS.addListener(DbzClient::tick);
        NeoForge.EVENT_BUS.addListener(Effects::render);
        NeoForge.EVENT_BUS.addListener(DbzClient::scroll);
        modBus.addListener(Renderers::entities);
        modBus.addListener(Renderers::layers);
    }

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.dbzblock." + name, code, KeyMapping.CATEGORY_MISC);
    }

    private static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            last = null;
            joinTicks = 0;
            return;
        }
        boolean free = mc.screen == null;
        InputPayload now = new InputPayload(free && CHARGE.isDown(), free && KAME.isDown(), free && TRANSFORM.isDown(), free && FLY.isDown());
        boolean hasRace = mc.player.getData(DbzMod.PLAYER_DATA).hasRace();
        if (joinTicks < 40) joinTicks++;
        else if (joinTicks == 40 && mc.screen == null) {
            joinTicks++;
            if (!hasRace) mc.setScreen(new RaceScreen());
        }
        while (MENU.consumeClick()) mc.setScreen(hasRace ? new CharacterScreen() : new RaceScreen());
        if (!now.equals(last)) {
            last = now;
            ClientPacketDistributor.sendToServer(now);
        }
    }

    private static void scroll(InputEvent.MouseScrollingEvent event) {
        if (Minecraft.getInstance().screen == null && SELECT.isDown() && event.getScrollDeltaY() != 0) {
            ClientPacketDistributor.sendToServer(new ActionPayload(3, event.getScrollDeltaY() > 0 ? -1 : 1));
            event.setCanceled(true);
        }
    }

    private static void hud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        Combat c = mc.player.getData(DbzMod.COMBAT);
        PlayerData d = mc.player.getData(DbzMod.PLAYER_DATA);
        if (!d.hasRace()) {
            g.drawString(mc.font, "Pulsa M para crear tu personaje", 8, 8, 0xFFFFD640);
            return;
        }
        Tech tech = Tech.ALL[Math.floorMod(c.tech(), Tech.ALL.length)];
        int accent = 0xFF000000 | (c.form() > 0 ? Forms.color(d.raza(), c.form()) : 0xFF9020);
        g.fill(4, 4, 160, 72, 0xA0101420);
        g.fill(4, 4, 7, 72, accent);
        g.drawString(mc.font, d.raza().toUpperCase() + "  Nv " + d.nivel(), 12, 8, accent);
        bar(g, 20, mc.player.getHealth() / mc.player.getMaxHealth(), 0xFFFF6060, 0xFFA01818);
        bar(g, 31, c.ki() / (float) Combat.MAX_KI, 0xFF7FF0FF, 0xFF1565D8);
        g.drawString(mc.font, "Poder " + d.power() * (1 + c.form()), 12, 42, 0xFFFFFFFF);
        g.drawString(mc.font, c.form() > 0 ? Forms.of(d.raza())[c.form() - 1] : "Base", 12, 52, accent);
        g.drawString(mc.font, "> " + tech.name() + " (" + tech.cost() + ")", 12, 62, 0xFF000000 | tech.color());
        if (c.kame() > 0) {
            int x = g.guiWidth() / 2 - 41, y = g.guiHeight() / 2 + 14;
            g.fill(x, y, x + 82, y + 6, 0xFF101018);
            g.fill(x + 1, y + 1, x + 1 + 80 * Math.min(c.kame(), tech.charge()) / tech.charge(), y + 5,
                    c.kame() >= tech.charge() ? 0xFF000000 | tech.color() : 0xFF777777);
        }
    }

    private static void bar(GuiGraphics g, int y, float value, int top, int bottom) {
        g.fill(12, y, 154, y + 8, 0xFF05070C);
        g.fillGradient(13, y + 1, 13 + (int) (140 * Math.max(0, Math.min(1, value))), y + 7, top, bottom);
    }
}
