package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;

public class FireStillBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    public static final int TIME_HEAT = 100;
    public static final int TIME_SLOW = 160;
    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int a, ItemStack b) {
            if (a == 0) return b.is(ModBlocks.MASH.get());
            return a == 1 && (b.is(ModBlocks.VODKA_BOTTLE.get()) || b.is(ModBlocks.RECTIFIED_VODKA.get()));
        }

        @Override
        protected void onContentsChanged(int a) {
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    };
    private int progress;
    private boolean heated;
    private boolean fast;
    private boolean coil;

    public boolean hasCoil() {
        return coil;
    }

    public void setCoil(boolean a) {
        coil = a;
        setChanged();
    }

    public int getTime() {
        int a = timeFor(fast);
        return coil ? Math.max(25, a / 2) : a;
    }

    public FireStillBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.FIRE_STILL_ENTITY.get(), a, b);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public int getProgress() {
        return progress;
    }

    public boolean isHeated() {
        return heated;
    }

    public boolean isFast() {
        return fast;
    }

    public static int timeFor(boolean a) {
        return a ? TIME_HEAT : TIME_SLOW;
    }

    public static void tick(Level a, BlockPos b, BlockState c, FireStillBlockEntity d) {
        int heat = FireStillBlock.heatLevel(a, b);
        boolean e = heat > 0;
        boolean f = heat == 2;
        d.heated = e;
        d.fast = f;
        if (e && a instanceof ServerLevel g && g.random.nextInt(8) == 0) {
            g.sendParticles(ParticleTypes.SMOKE, b.getX() + 0.5, b.getY() + 1.05, b.getZ() + 0.5, 1, 0.15, 0.05, 0.15, 0.01);
        }
        ItemStack h = d.inventory.getStackInSlot(0);
        ItemStack curOut = d.inventory.getStackInSlot(1);
        net.minecraft.world.item.Item wantItem = d.coil ? ModBlocks.RECTIFIED_VODKA.get() : ModBlocks.VODKA_BOTTLE.get();
        boolean i = !h.isEmpty() && h.is(ModBlocks.MASH.get()) && (curOut.isEmpty() || (curOut.is(wantItem) && curOut.getCount() < curOut.getMaxStackSize()));
        if (!e || !i) {
            if (d.progress != 0) {
                d.progress = 0;
                d.setChanged();
            }
            return;
        }
        d.progress++;
        if (d.progress >= d.getTime()) {
            d.progress = 0;
            String j = h.hasTag() ? h.getTag().getString("Flavor") : "plain";
            h.shrink(1);
            ItemStack k = new ItemStack(d.coil ? ModBlocks.RECTIFIED_VODKA.get() : ModBlocks.VODKA_BOTTLE.get());
            k.getOrCreateTag().putString("Flavor", j);
            d.inventory.insertItem(1, k, false);
            d.setChanged();
        } else if (d.progress % 20 == 0) d.setChanged();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        a.add(Component.translatable(heated ? "create_winter.goggles.heat_on" : "create_winter.goggles.heat_off").withStyle(heated ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        a.add(Component.translatable("create_winter.goggles.heat_speed", getTime()).withStyle(fast ? ChatFormatting.RED : ChatFormatting.YELLOW));
        a.add(Component.translatable("create_winter.goggles.progress", (int) (progress * 100f / getTime())).withStyle(ChatFormatting.AQUA));
        a.add(Component.translatable(coil ? "create_winter.goggles.coil_on" : "create_winter.goggles.coil_off").withStyle(coil ? ChatFormatting.AQUA : ChatFormatting.GRAY));
        a.add(Component.translatable("create_winter.goggles.input", inventory.getStackInSlot(0).getCount()).withStyle(ChatFormatting.WHITE));
        a.add(Component.translatable("create_winter.goggles.output", inventory.getStackInSlot(1).getCount()).withStyle(ChatFormatting.WHITE));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.put("Inventory", inventory.serializeNBT());
        a.putInt("Progress", progress);
        a.putBoolean("Coil", coil);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        inventory.deserializeNBT(a.getCompound("Inventory"));
        progress = a.getInt("Progress");
        coil = a.getBoolean("Coil");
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