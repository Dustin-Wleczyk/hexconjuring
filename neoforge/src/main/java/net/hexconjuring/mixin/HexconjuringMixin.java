package net.hexconjuring.mixin;

import net.hexconjuring.items.ConjuredTool;
import net.hexconjuring.items.HexconjuringItemRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class HexconjuringMixin {
    @Inject(method = "<init>(Lnet/minecraft/core/Holder;ILnet/minecraft/core/component/DataComponentPatch;)V", at = @At("RETURN"))
    private void hexconjuring$restoreLegacyCapacity(Holder<Item> item, int count, DataComponentPatch components, CallbackInfo ci) {
        if (!(item.value() instanceof ConjuredTool)) return;
        var stack = (ItemStack) (Object) this;
        var customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null || stack.has(HexconjuringItemRegistry.DURABILITY.get())) return;

        // The vanilla item DataFixer migrates Damage but leaves the owner-specific durability key here.
        int capacity = customData.copyTag().getIntOr("durability", -1);
        if (capacity < 0) return;
        stack.set(HexconjuringItemRegistry.DURABILITY.get(), capacity);
        stack.set(DataComponents.MAX_DAMAGE, Math.max(1, capacity));
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove("durability"));
    }

    @Inject(method = "getMaxDamage", at = @At("HEAD"), cancellable = true)
    private void conjuredZeroDurability(CallbackInfoReturnable<Integer> result) {
        var stack = (ItemStack) (Object) this;
        if (stack.getItem() instanceof ConjuredTool
            && stack.getOrDefault(HexconjuringItemRegistry.DURABILITY.get(), 0) == 0) {
            result.setReturnValue(0);
        }
    }
}
