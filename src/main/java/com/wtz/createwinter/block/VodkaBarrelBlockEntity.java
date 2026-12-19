package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.item.VodkaBottleItem;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;

public class VodkaBarrelBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    public static final int AGE_TIME = 200;
    private final ItemStackHandler inventory = new ItemStackHandler(9) {
        @Override
        public boolean isItemValid(int a, ItemStack b) {
            return b.getItem() instanceof VodkaBottleItem;
        }

        @Override
        protected void onContentsChanged(int a) {
            setChanged();
            if (!batch && level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    };
    private boolean batch;
    private int timer;
    private String label = "";
    private String extra = "plain";

    public String getLabel() {
        return label;
    }

    public void setLabel(String a) {
        label = a == null ? "" : a;
        setChanged();
    }

    public String getExtra() {
        return extra;
    }

    public void setExtra(String a) {
        extra = a == null || a.isEmpty() ? "plain" : a;
        setChanged();
    }

    public VodkaBarrelBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.VODKA_BARREL_ENTITY.get(), a, b);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public int getTimer() {
        return timer;
    }

    public int countBottles() {
        int a = 0;
        for (int b = 0; b < inventory.getSlots(); b++) if (!inventory.getStackInSlot(b).isEmpty()) a++;
        return a;
    }

    public static void tick(Level a, BlockPos b, BlockState c, VodkaBarrelBlockEntity d) {
        boolean e = false;
        for (int f = 0; f < d.inventory.getSlots(); f++) {
            if (d.inventory.getStackInSlot(f).getItem() instanceof VodkaBottleItem) {
                e = true;
                break;
            }
        }
        if (!e) {
            if (d.timer != 0) {
                d.timer = 0;
                d.setChanged();
            }
            return;
        }
        d.timer++;
        if (d.timer >= AGE_TIME) {
            d.timer = 0;
            d.batch = true;
            for (int f = 0; f < d.inventory.getSlots(); f++) {
                ItemStack g = d.inventory.getStackInSlot(f);
                if (g.getItem() instanceof VodkaBottleItem && VodkaBottleItem.getAged(g) < 3) {
                    VodkaBottleItem.setAged(g, VodkaBottleItem.getAged(g) + 1);
                    d.inventory.setStackInSlot(f, g);
                }
            }
            d.batch = false;
            d.setChanged();
            if (d.level != null) d.level.sendBlockUpdated(b, c, c, Block.UPDATE_ALL);
        } else if (d.timer % 20 == 0) d.setChanged();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        a.add(Component.translatable("create_winter.goggles.bottles", countBottles(), 9).withStyle(ChatFormatting.WHITE));
        a.add(Component.translatable("create_winter.goggles.aging", (int) (timer * 100f / AGE_TIME)).withStyle(ChatFormatting.GOLD));
        int c = 0;
        for (int d = 0; d < inventory.getSlots(); d++) {
            if (inventory.getStackInSlot(d).getItem() instanceof VodkaBottleItem e) c = Math.max(c, e.getGrade());
        }
        a.add(Component.translatable("create_winter.goggles.grade", c).withStyle(ChatFormatting.AQUA));
        if (!"plain".equals(extra)) a.add(Component.translatable("tooltip.create_winter.vodka.flavor." + extra).withStyle(ChatFormatting.LIGHT_PURPLE));
        if (!label.isEmpty()) a.add(Component.literal(label).withStyle(ChatFormatting.YELLOW));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.put("Inventory", inventory.serializeNBT());
        a.putInt("Timer", timer);
        a.putString("Label", label);
        a.putString("Extra", extra);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        inventory.deserializeNBT(a.getCompound("Inventory"));
        timer = a.getInt("Timer");
        label = a.getString("Label");
        extra = a.getString("Extra");
        if (extra.isEmpty()) extra = "plain";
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