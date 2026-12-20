package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.item.VodkaBottleItem;
import com.wtz.createwinter.recipe.AlcoholRecipes;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;

public class InfusionJarBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    private final ItemStackHandler inventory = new ItemStackHandler(4) {
        @Override
        public boolean isItemValid(int a, ItemStack b) {
            if (a == 0) return b.getItem() instanceof VodkaBottleItem;
            if (a == 1 || a == 2) return !b.isEmpty();
            return a == 3;
        }

        @Override
        protected void onContentsChanged(int a) {
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    };
    private int progress;
    private int total = 160;

    public InfusionJarBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.INFUSION_JAR_ENTITY.get(), a, b);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public static boolean flavorItem(ItemStack a) {
        if (a.isEmpty()) return false;
        if (a.is(ModBlocks.MALT_GRAIN.get()) || a.is(ModBlocks.FROST_MINT.get()) || a.is(ModBlocks.SMOKED_SPICE.get()) || a.is(ModBlocks.FROST_PETAL.get()) || a.is(ModBlocks.FLAME_PETAL.get()) || a.is(ModBlocks.FROST_CRYSTAL.get()) || a.is(ModBlocks.NECTAR.get())) return true;
        return a.is(net.minecraft.world.item.Items.HONEYCOMB) || a.is(net.minecraft.world.item.Items.SUGAR) || a.is(net.minecraft.world.item.Items.SWEET_BERRIES) || a.is(net.minecraft.world.item.Items.APPLE) || a.is(net.minecraft.world.item.Items.COCOA_BEANS);
    }

    public ItemStack insertBase(ItemStack a) {
        if (a.isEmpty() || !(a.getItem() instanceof VodkaBottleItem)) return a;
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

    public ItemStack insertFlavorOnly(ItemStack a, int b) {
        if (b < 1 || b > 2 || a.isEmpty()) return a;
        ItemStack c = inventory.getStackInSlot(b);
        if (c.isEmpty()) {
            int d = Math.min(a.getCount(), a.getMaxStackSize());
            inventory.setStackInSlot(b, a.split(d));
            return a;
        }
        if (ItemStack.isSameItemSameTags(c, a)) {
            int d = Math.min(a.getCount(), c.getMaxStackSize() - c.getCount());
            c.grow(d);
            a.shrink(d);
            setChanged();
        }
        return a;
    }

    public int getProgress() {
        return progress;
    }

    public int getTotal() {
        return total;
    }

    private AlcoholRecipes.Infusion current() {
        return AlcoholRecipes.findInfusion(inventory.getStackInSlot(0), inventory.getStackInSlot(1), inventory.getStackInSlot(2));
    }

    private boolean canStore(ItemStack a, ItemStack b) {
        if (a.isEmpty()) return true;
        if (!ItemStack.isSameItem(a, b)) return false;
        return a.getCount() < a.getMaxStackSize();
    }

    public static void tick(Level a, BlockPos b, BlockState c, InfusionJarBlockEntity d) {
        AlcoholRecipes.Infusion e = d.current();
        if (e == null) {
            if (d.progress != 0) {
                d.progress = 0;
                d.setChanged();
            }
            return;
        }
        ItemStack f = new ItemStack(e.out().get());
        if (!d.canStore(d.inventory.getStackInSlot(3), f)) {
            if (d.progress != 0) {
                d.progress = 0;
                d.setChanged();
            }
            return;
        }
        d.total = e.time();
        d.progress++;
        if (a.getGameTime() % 30 == 0 && a instanceof ServerLevel g) {
            g.sendParticles(ParticleTypes.HAPPY_VILLAGER, b.getX() + 0.5, b.getY() + 0.8, b.getZ() + 0.5, 1, 0.2, 0.1, 0.2, 0.01);
        }
        if (d.progress >= d.total) {
            d.progress = 0;
            for (int i = 0; i < 3; i++) {
                ItemStack h = d.inventory.getStackInSlot(i);
                if (h.isEmpty()) continue;
                h.shrink(1);
                if (h.isEmpty()) d.inventory.setStackInSlot(i, ItemStack.EMPTY);
            }
            ItemStack out = d.inventory.getStackInSlot(3);
            if (out.isEmpty()) d.inventory.setStackInSlot(3, f);
            else out.grow(1);
            d.setChanged();
            a.playSound(null, b, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.7f, 1.35f);
            if (a instanceof ServerLevel g) {
                g.sendParticles(ParticleTypes.HAPPY_VILLAGER, b.getX() + 0.5, b.getY() + 0.9, b.getZ() + 0.5, 4, 0.25, 0.12, 0.25, 0.02);
            }
        } else if (d.progress % 20 == 0) d.setChanged();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        AlcoholRecipes.Infusion c = current();
        if (c == null) a.add(Component.translatable("create_winter.goggles.infusion_idle").withStyle(ChatFormatting.GRAY));
        else {
            a.add(Component.translatable("create_winter.goggles.infusion", new ItemStack(c.out().get()).getHoverName()).withStyle(ChatFormatting.GOLD));
            a.add(Component.translatable("create_winter.goggles.progress", (int) (progress * 100f / Math.max(1, total))).withStyle(ChatFormatting.AQUA));
        }
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.put("Inventory", inventory.serializeNBT());
        a.putInt("Progress", progress);
        a.putInt("Total", total);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        inventory.deserializeNBT(a.getCompound("Inventory"));
        progress = a.getInt("Progress");
        total = Math.max(80, a.getInt("Total"));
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
