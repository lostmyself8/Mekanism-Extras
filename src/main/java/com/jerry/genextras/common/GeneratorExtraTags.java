package com.jerry.genextras.common;

import com.jerry.mekextras.MekanismExtras;

import mekanism.api.MekanismRegistries.Keys;
import mekanism.api.chemical.Chemical;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;

public class GeneratorExtraTags {

    private GeneratorExtraTags() {}

    public static class BlockItems {

        private BlockItems() {}

        public static final BlockItemTagId STRUCTURES_NAQUADAH = tag("structures/reactors/naquadah");

        private static BlockItemTagId tag(String name) {
            Identifier tag = MekanismExtras.rl(name);
            return BlockItemTagId.create(tag, tag);
        }
    }

    public static class Items {

        private Items() {}

        public static final TagKey<Item> BUCKETS_POLONIUM_CONTAINING_SOLUTION = commonTag("buckets/polonium_containing_solution");
        public static final TagKey<Item> BUCKETS_POLONIUM208 = commonTag("buckets/polonium-208");

        private static TagKey<Item> commonTag(String name) {
            return ItemTags.create(Identifier.fromNamespaceAndPath("c", name));
        }
    }

    public static class Fluids {

        private Fluids() {}

        public static final TagKey<Fluid> POLONIUM_CONTAINING_SOLUTION = commonTag("polonium_containing_solution");
        public static final TagKey<Fluid> POLONIUM208 = commonTag("polonium-208");

        private static TagKey<Fluid> commonTag(String name) {
            return FluidTags.create(Identifier.fromNamespaceAndPath("c", name));
        }
    }

    public static class Chemicals {

        private Chemicals() {}

        public static final TagKey<Chemical> RICH_NAQUADAH_FUEL = tag("rich_naquadah_fuel");
        public static final TagKey<Chemical> RICH_URANIUM_FUEL = tag("rich_uranium_fuel");
        public static final TagKey<Chemical> NAQUADAH_URANIUM_FUEL = tag("naquadah_uranium_fuel");
        public static final TagKey<Chemical> POLONIUM_CONTAINING_STEAM = tag("polonium_containing_steam");
        public static final TagKey<Chemical> POLONIUM208 = tag("polonium-208");

        private static TagKey<Chemical> tag(String name) {
            return TagKey.create(Keys.CHEMICAL, MekanismExtras.rl(name));
        }
    }
}
