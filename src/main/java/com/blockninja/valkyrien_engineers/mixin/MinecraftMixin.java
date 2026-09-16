package com.blockninja.valkyrien_engineers.mixin;

import com.blockninja.valkyrien_engineers.client.ModKeyBindings;
import com.blockninja.valkyrien_engineers.entity.ControlSeatEntity;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import static com.blockninja.valkyrien_engineers.ValkyrienEngineers.MOD_ID;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Shadow
    public LocalPlayer player;

    @Shadow
    public Options options;

    /**
     * Make sure no other mods touch our shit like idiots
     */
    private boolean valkyrien_engineers$check(KeyMapping actual, KeyMapping expected, String which) {
        if (actual == expected) return true;
        if (!valkyrien_engineers$warnedOrdinal) {
            valkyrien_engineers$warnedOrdinal = true;
            LogUtils.getLogger().error(
                MOD_ID+": Someone messed with Minecraft.handleKeybinds, and broke our ordinals. We expected {} but found {}. " +
                        "Q and E WILL NOT WORK for ship control. Either remove whatever mod changed the ordinals, or rebind the " +
                        "roll keys to something other than Q and E.",
                which, actual.getName());
        }
        return false;
    }

    private static boolean valkyrien_engineers$warnedOrdinal = false;

    @Unique
    private boolean valkyrien_engineers$isPiloting() {
        return this.player != null && this.player.getVehicle() instanceof ControlSeatEntity;
    }

    /**
     * Only suppress if our keybinds actually conflict
     */
    @Unique
    private boolean valkyrien_engineers$consume(KeyMapping keyMapping, KeyMapping expected, String which) {
        if (valkyrien_engineers$check(keyMapping, expected, which)
            && valkyrien_engineers$isPiloting()
            && ModKeyBindings.conflictsWithRoll(keyMapping)) {
            while (keyMapping.consumeClick()) {
                // drain, so it doesn't trigger when the player dismounts
            }
            return false;
        }

        return keyMapping.consumeClick();
    }

    /**
     * Cancel the E key
     */
    @Redirect(
        method = "handleKeybinds",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/KeyMapping;consumeClick()Z",
            ordinal = 4
        )
    )
    private boolean valkyrien_engineers$suppressInventoryKey(KeyMapping keyMapping) {
        return valkyrien_engineers$consume(keyMapping, this.options.keyInventory, "keyInventory");
    }

    /**
     * Cancel the Q key
     */
    @Redirect(
        method = "handleKeybinds",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/KeyMapping;consumeClick()Z",
            ordinal = 7
        )
    )
    private boolean valkyrien_engineers$suppressDropKey(KeyMapping keyMapping) {
        return valkyrien_engineers$consume(keyMapping, this.options.keyDrop, "keyDrop");
    }
}
