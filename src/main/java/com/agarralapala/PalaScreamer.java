package com.agarralapala;

import com.mojang.brigadier.Command;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.commands.Commands;

import java.util.Random;

@Mod.EventBusSubscriber(modid = AgarraLaPalaMod.MODID, value = Dist.CLIENT)
public class PalaScreamer {

    private static final ResourceLocation PALA =
            new ResourceLocation(AgarraLaPalaMod.MODID, "textures/gui/pala.png");
    private static final int TEX_SIZE = 447;

    // Intervalo aleatorio entre sustos (en ticks, 20 ticks = 1 segundo)
    private static final int MIN_DELAY = 20 * 30;   // 30 segundos
    private static final int MAX_DELAY = 20 * 180;  // 3 minutos
    // Duracion del susto
    private static final int DURATION = 40;         // 2 segundos

    private static final Random RANDOM = new Random();

    private static int ticksUntilScare = nextDelay();
    private static int scareTicksLeft = 0;

    private static int nextDelay() {
        return MIN_DELAY + RANDOM.nextInt(MAX_DELAY - MIN_DELAY);
    }

    private static void trigger() {
        scareTicksLeft = DURATION;
        Minecraft mc = Minecraft.getInstance();
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.GHAST_SCREAM, 0.6F, 1.0F));
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (mc.isPaused()) return;

        if (scareTicksLeft > 0) {
            scareTicksLeft--;
            return;
        }
        if (--ticksUntilScare <= 0) {
            trigger();
            ticksUntilScare = nextDelay();
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (scareTicksLeft <= 0) return;

        GuiGraphics g = event.getGuiGraphics();
        int w = g.guiWidth();
        int h = g.guiHeight();

        // fondo blanco como la imagen original
        g.fill(0, 0, w, h, 0xFFFFFFFF);

        // imagen centrada, tan grande como entre en pantalla
        int size = Math.min(w, h);
        int x = (w - size) / 2;
        int y = (h - size) / 2;
        g.blit(PALA, x, y, size, size, 0, 0, TEX_SIZE, TEX_SIZE, TEX_SIZE, TEX_SIZE);
    }

    // Comando de prueba: /pala
    @SubscribeEvent
    public static void onRegisterCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("pala").executes(ctx -> {
                    trigger();
                    return Command.SINGLE_SUCCESS;
                })
        );
    }
}
