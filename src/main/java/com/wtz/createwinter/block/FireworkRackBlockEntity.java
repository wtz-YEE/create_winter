package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.item.FireworkTubeItem;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;

public class FireworkRackBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    private final ItemStackHandler inventory = new ItemStackHandler(6) {
        @Override
        public boolean isItemValid(int a, ItemStack b) {
            return b.getItem() instanceof FireworkTubeItem;
        }

        @Override
        protected void onContentsChanged(int a) {
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    };
    private boolean prev;

    public FireworkRackBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.FIREWORK_RACK_ENTITY.get(), a, b);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public int count() {
        int a = 0;
        for (int b = 0; b < 6; b++) if (inventory.getStackInSlot(b).getItem() instanceof FireworkTubeItem) a += inventory.getStackInSlot(b).getCount();
        return a;
    }

    public static void tick(Level a, BlockPos b, BlockState c, FireworkRackBlockEntity d) {
        boolean any = false;
        for (int i = 0; i < 6; i++) {
            if (!d.inventory.getStackInSlot(i).isEmpty()) { any = true; break; }
        }
        if (!any) {
            d.prev = false;
            return;
        }
        boolean e = a.hasNeighborSignal(b);
        if (e && !d.prev) d.launch(a, b);
        d.prev = e;
    }

    public void launch(Level a, BlockPos b) {
        int c = 0;
        for (int d = 0; d < 6 && c < 9; d++) {
            ItemStack e = inventory.getStackInSlot(d);
            if (!(e.getItem() instanceof FireworkTubeItem)) continue;
            int f = Math.min(3, e.getCount());
            for (int g = 0; g < f && c < 9; g++, c++) {
                ItemStack h = new ItemStack(Items.FIREWORK_ROCKET);
                CompoundTag i = h.getOrCreateTag();
                CompoundTag j = new CompoundTag();
                j.putByte("Flight", (byte) 1);
                ListTag k = new ListTag();
                CompoundTag l = new CompoundTag();
                l.putByte("Type", (byte) 1);
                int[] m = c % 3 == 0 ? new int[]{0xBFE6FF, 0x5AA7D6} : c % 3 == 1 ? new int[]{0xFFB3D1, 0xF7A8D8} : new int[]{0xFFE08A, 0xFF9E5A};
                l.putIntArray("Colors", m);
                k.add(l);
                j.put("Explosions", k);
                i.put("Fireworks", j);
                net.minecraft.world.entity.projectile.FireworkRocketEntity n = new net.minecraft.world.entity.projectile.FireworkRocketEntity(a, b.getX() + 0.5 + (c % 3 - 1) * 0.3, b.getY() + 1.0, b.getZ() + 0.5 + (c / 3 - 1) * 0.3, h);
                n.setDeltaMovement((c % 3 - 1) * 0.06, 0.55 + (c % 2) * 0.12, (c / 3 - 1) * 0.06);
                a.addFreshEntity(n);
            }
            e.shrink(f);
            inventory.setStackInSlot(d, e.isEmpty() ? ItemStack.EMPTY : e);
        }
        if (c > 0) {
            a.playSound(null, b, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 1.0f, 1.0f);
            setChanged();
            a.sendBlockUpdated(b, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        a.add(Component.translatable("create_winter.goggles.rack", count()).withStyle(ChatFormatting.AQUA));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.put("Inventory", inventory.serializeNBT());
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        inventory.deserializeNBT(a.getCompound("Inventory"));
    }
}