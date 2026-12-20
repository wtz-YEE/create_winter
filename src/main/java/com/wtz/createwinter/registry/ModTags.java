package com.wtz.createwinter.registry;

import com.wtz.createwinter.CreateWinter;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class ModTags {
    public static final TagKey<Block> HEAT_SOURCES = TagKey.create(Registries.BLOCK, CreateWinter.asResource("heat_sources"));
}