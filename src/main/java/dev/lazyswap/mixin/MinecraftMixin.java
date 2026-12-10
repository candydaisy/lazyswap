package dev.lazyswap.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.lazyswap.LazySwap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow public LocalPlayer player;
    @Shadow public ClientLevel level;
    @Shadow public MultiPlayerGameMode gameMode;
    @Shadow public HitResult hitResult;

    @WrapOperation(
            method = "startAttack",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getAttackAnimation()Lnet/minecraft/world/item/component/SwingAnimation;")
    )
    private SwingAnimation lazyswap$onStartAttack(
            ItemStack instance,
            Operation<SwingAnimation> original,
            @Local(ordinal = 0) LocalRef<ItemStack> itemStackRef
    ) {
        if (LazySwap.onStartAttack(player, level, hitResult, instance)) {
            // Push the carried slot immediately so miss swings (and piercing attacks) match on the server.
            ((MultiPlayerGameModeAccessor) gameMode).lazyswap$ensureHasSentCarriedItem();
            ItemStack swapped = player.getItemInHand(InteractionHand.MAIN_HAND);
            itemStackRef.set(swapped);
            return original.call(swapped);
        }
        return original.call(instance);
    }
}
