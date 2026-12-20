package com.wtz.createwinter.block;

import com.wtz.createwinter.recipe.AlcoholRecipes;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

public class GrainMillBlockEntity extends BlockEntity {
    public static final int TIME = 100;
    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int a, ItemStack b) {
            if (a == 0) return GrainMillBlockEntity.grindResult(b) != null;
            return a == 1;
        }

        @Override
        protected void onContentsChanged(int a) {
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    };
    private int progress;

    public GrainMillBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.GRAIN_MILL_ENTITY.get(), a, b);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ItemStack insertInput(ItemStack a) {
        if (a.isEmpty() || grindResult(a) == null) return a;
        ItemStack b = inventory.getStackInSlot(0);
        if (b.isEmpty()) {
            int c = Math.min(a.getCount(), a.getMaxStackSize());
            inventory.setStackInSlot(0, a.split(c));
            return a;
        }
        if (ItemStack.isSameItemSameTags(b, a)) {
            int c = Math.min(a.getCount(), b.getMaxStackSize() - b.getCount());
            b.grow(c);
            a.shrink(c);
            setChanged();
        }
        return a;
    }

    public int getProgress() {
        return progress;
    }

    public int getTotal() {
        return TIME;
    }

    public int getTime() {
        return TIME;
    }

    public static Item grindResult(ItemStack a) {
        if (a.isEmpty()) return null;
        if (a.is(ModBlocks.BARLEY_EAR.get())) return ModBlocks.MALT_GRAIN.get();
        if (a.is(Items.WHEAT)) return ModBlocks.GRAIN_GRIST.get();
        if (a.is(Items.POTATO)) return ModBlocks.STARCH.get();
        if (a.is(Items.COCOA_BEANS)) return ModBlocks.COCOA_SOLID.get();
        return null;
    }

    public static void tick(Level a, BlockPos b, BlockState c, GrainMillBlockEntity d) {
        ItemStack e = d.inventory.getStackInSlot(0);
        Item f = grindResult(e);
        if (f == null) {
            if (d.progress != 0) {
                d.progress = 0;
                d.setChanged();
            }
            return;
        }
        ItemStack g = new ItemStack(f);
        if (!d.inventory.insertItem(1, g.copy(), true).isEmpty()) {
            if (d.progress != 0) {
                d.progress = 0;
                d.setChanged();
            }
            return;
        }
        d.progress++;
        if (d.progress >= TIME) {
            d.progress = 0;
            e.shrink(1);
            d.inventory.insertItem(1, g, false);
            d.setChanged();
            if (a.getGameTime() % 20 == 0) a.playSound(null, b, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.6f, 1.15f);
            if (a instanceof ServerLevel h && a.getGameTime() % 8 == 0) {
                h.sendParticles(ParticleTypes.CLOUD, b.getX() + 0.5, b.getY() + 0.95, b.getZ() + 0.5, 2, 0.18, 0.05, 0.18, 0.01);
            }
        } else if (d.progress % 20 == 0) d.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.put("Inventory", inventory.serializeNBT());
        a.putInt("Progress", progress);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        inventory.deserializeNBT(a.getCompound("Inventory"));
        progress = a.getInt("Progress");
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
