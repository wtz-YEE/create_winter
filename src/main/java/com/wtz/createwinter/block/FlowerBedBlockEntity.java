package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.item.PetalColors;
import com.wtz.createwinter.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;

import java.util.List;

public class FlowerBedBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    private final ItemStackHandler out = new ItemStackHandler(3) {
        @Override
        public boolean isItemValid(int a, ItemStack b) {
            return false;
        }

        @Override
        protected void onContentsChanged(int a) {
            setChanged();
        }
    };
    private final LazyOptional<ItemStackHandler> cap = LazyOptional.of(() -> out);
    private boolean filled;
    private int planted;
    private int growth;
    private String flower = "";

    public FlowerBedBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.FLOWER_BED_ENTITY.get(), a, b);
    }

    public int getPlanted() {
        return planted;
    }

    public String getFlower() {
        return flower;
    }

    public ItemStack getFlowerStack() {
        if (flower.isEmpty()) return ItemStack.EMPTY;
        var a = ForgeRegistries.ITEMS.getValue(new ResourceLocation(flower));
        return a == null ? ItemStack.EMPTY : new ItemStack(a);
    }

    public void setFlower(String a) {
        flower = a == null ? "" : a;
        setChanged();
    }

    public void setPlanted(int a) {
        planted = Math.max(0, Math.min(4, a));
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    public int getGrowth() {
        return growth;
    }

    public void setGrowth(int a) {
        growth = a;
        setChanged();
    }

    public void fillOutput(Level a, BlockPos b) {
        if (!out.getStackInSlot(0).isEmpty() || !out.getStackInSlot(1).isEmpty() || !out.getStackInSlot(2).isEmpty()) return;
        ItemStack c = getFlowerStack();
        if (c.isEmpty() || planted <= 0) return;
        out.setStackInSlot(0, new ItemStack(PetalColors.petal(flower), planted));
        out.setStackInSlot(1, new ItemStack(ModBlocks.NECTAR.get(), 1));
        boolean d = false;
        float e = a.getBiome(b).value().getBaseTemperature();
        if (e < 0.15f) {
            d = true;
            if (a.random.nextFloat() < 0.4f) out.setStackInSlot(2, new ItemStack(ModBlocks.FROST_PETAL.get(), 1 + a.random.nextInt(2)));
        } else if (nearLava(a, b)) {
            d = true;
            if (a.random.nextFloat() < 0.4f) out.setStackInSlot(2, new ItemStack(ModBlocks.FLAME_PETAL.get(), 1 + a.random.nextInt(2)));
        }
        filled = true;
        setChanged();
    }

    public static boolean nearLava(Level a, BlockPos b) {
        for (BlockPos c : BlockPos.betweenClosed(b.offset(-3, -1, -3), b.offset(3, 1, 3))) {
            if (a.getFluidState(c).is(Fluids.LAVA)) return true;
        }
        return false;
    }

    public boolean outputsEmpty() {
        return out.getStackInSlot(0).isEmpty() && out.getStackInSlot(1).isEmpty() && out.getStackInSlot(2).isEmpty();
    }

    public void popOutputs(Level a, BlockPos b) {
        for (int c = 0; c < 3; c++) {
            ItemStack d = out.getStackInSlot(c);
            if (!d.isEmpty()) {
                Block.popResource(a, b, d.copy());
                out.setStackInSlot(c, ItemStack.EMPTY);
            }
        }
        setChanged();
        filled = false;
    }

    public ItemStackHandler getOut() {
        return out;
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> a, Direction b) {
        if (a == ForgeCapabilities.ITEM_HANDLER) return cap.cast();
        return super.getCapability(a, b);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        cap.invalidate();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        a.add(Component.translatable("create_winter.goggles.bed_plants", planted, 4).withStyle(ChatFormatting.WHITE));
        if (!flower.isEmpty()) a.add(Component.literal(flower.replace("minecraft:", "")).withStyle(ChatFormatting.LIGHT_PURPLE));
        int c = getBlockState().getValue(FlowerBedBlock.AGE);
        a.add(Component.translatable("create_winter.goggles.bed_growth", c >= 2 ? 100 : growth * 100 / 200).withStyle(ChatFormatting.AQUA));
        if (!out.getStackInSlot(0).isEmpty()) a.add(Component.translatable("create_winter.goggles.bed_ready").withStyle(ChatFormatting.GREEN));
        return true;
    }

    public static void tick(Level a, BlockPos b, BlockState c, FlowerBedBlockEntity d) {
        if (d.planted <= 0) return;
        if (c.getValue(FlowerBedBlock.AGE) >= 2) {
            if (d.outputsEmpty()) {
                if (d.filled) {
                    d.filled = false;
                    d.growth = 0;
                    a.setBlockAndUpdate(b, c.setValue(FlowerBedBlock.AGE, 0));
                } else {
                    d.fillOutput(a, b);
                }
            }
            return;
        }
        d.growth++;
        if (d.growth >= 200) {
            d.growth = 0;
            a.setBlockAndUpdate(b, c.setValue(FlowerBedBlock.AGE, 2));
            d.setChanged();
        } else if (d.growth % 40 == 0) {
            d.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.putInt("Planted", planted);
        a.putInt("Growth", growth);
        a.putString("Flower", flower);
        a.put("Out", out.serializeNBT());
        a.putBoolean("Filled", filled);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        planted = a.getInt("Planted");
        growth = a.getInt("Growth");
        flower = a.getString("Flower");
        if (a.contains("Out")) out.deserializeNBT(a.getCompound("Out"));
        filled = a.getBoolean("Filled");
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