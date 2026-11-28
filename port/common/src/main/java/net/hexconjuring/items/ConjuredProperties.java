package net.hexconjuring.items;
/** Remove the native enchantable component: upstream material enchantability is zero. */
public final class ConjuredProperties {
 public static final net.minecraft.world.item.ToolMaterial MATERIAL = new net.minecraft.world.item.ToolMaterial(
     net.minecraft.tags.BlockTags.INCORRECT_FOR_IRON_TOOL, 20, 9.5f, 0f, 1,
     net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
         net.minecraft.resources.Identifier.fromNamespaceAndPath("hexconjuring", "unrepairable")));
 public static net.minecraft.world.item.Item.Properties noEnchant(net.minecraft.world.item.Item.Properties properties){return properties.component(net.minecraft.core.component.DataComponents.ENCHANTABLE,null);}
}
