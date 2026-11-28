package net.hexconjuring.items
class ConjuredSwordItem(properties:net.minecraft.world.item.Item.Properties):net.minecraft.world.item.Item(ConjuredProperties.noEnchant(properties.sword(ConjuredProperties.MATERIAL,6f,-2.4f))),ConjuredTool {
 override fun isFoil(stack:net.minecraft.world.item.ItemStack)=true
 override fun getBarWidth(stack:net.minecraft.world.item.ItemStack)=java.lang.Math.round(13f-stack.damageValue*13f/stack.maxDamage)
 override fun getBarColor(stack:net.minecraft.world.item.ItemStack):Int {val f=kotlin.math.max(0f,(stack.maxDamage-stack.damageValue).toFloat()/stack.maxDamage);return net.minecraft.util.Mth.hsvToRgb(f/3f,1f,1f)}
}
