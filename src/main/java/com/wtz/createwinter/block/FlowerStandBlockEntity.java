package com.wtz.createwinter.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.wtz.createwinter.item.PetalColors;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;

public class FlowerStandBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    public static final int ROT_TIME = 2400;
    public static final int PRESERVE_TIME = 100;
    private final FluidTank cold = new FluidTank(1000) {
        @Override
        public boolean isFluidValid(FluidStack a) {
            return a.getFluid() == ModFluids.COLD_AIR.get();
        }

        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final LazyOptional<IFluidHandler> cap = LazyOptional.of(() -> cold);
    private final ItemStackHandler inventory = new ItemStackHandler(4) {
        @Override
        public boolean isItemValid(int a, ItemStack b) {
            if (a < 3) return b.getItem() == ModBlocks.PETALS[0].get() || isPetal(b);
            return b.is(ModBlocks.BOUQUET_ITEM.get());
        }

        @Override
        protected void onContentsChanged(int a) {
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    };
    private int rot;
    private int preserve;
    private final LazyOptional<ItemStackHandler> icap = LazyOptional.of(() -> inventory);

    public FlowerStandBlockEntity(BlockPos a, BlockState b) {
        super(ModBlocks.FLOWER_STAND_ENTITY.get(), a, b);
    }

    private static boolean isPetal(ItemStack a) {
        for (var b : ModBlocks.PETALS) if (a.is(b.get())) return true;
        return false;
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public FluidTank getCold() {
        return cold;
    }

    public int getPreserve() {
        return preserve;
    }

    public int getRot() {
        return rot;
    }

    public boolean isPreserved() {
        ItemStack a = inventory.getStackInSlot(3);
        return !a.isEmpty() && a.hasTag() && a.getTag().getBoolean("Preserved");
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> a, Direction b) {
        if (a == ForgeCapabilities.FLUID_HANDLER) return cap.cast();
        if (a == ForgeCapabilities.ITEM_HANDLER) return icap.cast();
        return super.getCapability(a, b);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        cap.invalidate();
        icap.invalidate();
    }

    public static void tick(Level a, BlockPos b, BlockState c, FlowerStandBlockEntity d) {
        ItemStack e = d.inventory.getStackInSlot(3);
        boolean f = e.isEmpty();
        if (f) {
            if (d.tryAssemble()) return;
            if (d.rot != 0) {
                d.rot = 0;
                d.setChanged();
            }
            return;
        }
        if (d.isPreserved()) {
            d.rot = 0;
            return;
        }
        if (d.cold.getFluidAmount() > 0) {
            if (a.getGameTime() % 20 == 0) {
                d.cold.drain(1, IFluidHandler.FluidAction.EXECUTE);
                d.preserve++;
                if (d.preserve >= PRESERVE_TIME) {
                    ItemStack g = e.copy();
                    g.getOrCreateTag().putBoolean("Preserved", true);
                    d.inventory.setStackInSlot(3, g);
                    d.preserve = 0;
                }
                d.setChanged();
            }
            return;
        }
        d.rot++;
        if (d.rot >= ROT_TIME) {
            d.rot = 0;
            int[] h = e.hasTag() && e.getTag().contains("Colors") ? e.getTag().getIntArray("Colors") : new int[]{0xF38BAA};
            int n = Math.max(1, h.length);
            for (int i = 0; i < n; i++) {
                int j = PetalColors.indexFromColor(h[Math.min(i, h.length - 1)]);
                Block.popResource(a, b, new ItemStack(ModBlocks.PETALS[j].get(), 1));
            }
            d.inventory.setStackInSlot(3, ItemStack.EMPTY);
        }
        if (d.rot % 40 == 0) d.setChanged();
    }

    private boolean tryAssemble() {
        ItemStack a = inventory.getStackInSlot(0);
        ItemStack b = inventory.getStackInSlot(1);
        ItemStack c = inventory.getStackInSlot(2);
        if (a.isEmpty() || b.isEmpty() || c.isEmpty()) return false;
        if (!isPetal(a) || !isPetal(b) || !isPetal(c)) return false;
        ItemStack d = new ItemStack(ModBlocks.BOUQUET_ITEM.get());
        d.getOrCreateTag().putIntArray("Colors", new int[]{PetalColors.colorOf(a), PetalColors.colorOf(b), PetalColors.colorOf(c)});
        inventory.setStackInSlot(3, d);
        for (int e = 0; e < 3; e++) inventory.extractItem(e, 1, false);
        preserve = 0;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        return true;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> a, boolean b) {
        a.add(Component.translatable("create_winter.goggles.cold_air", cold.getFluidAmount(), 1000).withStyle(ChatFormatting.AQUA));
        a.add(Component.translatable("create_winter.goggles.petals", inventory.getStackInSlot(0).getCount() + inventory.getStackInSlot(1).getCount() + inventory.getStackInSlot(2).getCount(), 3).withStyle(ChatFormatting.LIGHT_PURPLE));
        a.add(Component.translatable("create_winter.goggles.bouquet", inventory.getStackInSlot(3).isEmpty() ? 0 : 1).withStyle(ChatFormatting.WHITE));
        if (isPreserved()) a.add(Component.translatable("create_winter.goggles.preserved").withStyle(ChatFormatting.GREEN));
        else if (!inventory.getStackInSlot(3).isEmpty()) a.add(Component.translatable("create_winter.goggles.rot", (int) (rot * 100f / ROT_TIME)).withStyle(ChatFormatting.YELLOW));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag a) {
        super.saveAdditional(a);
        a.put("Inventory", inventory.serializeNBT());
        a.put("Cold", cold.writeToNBT(new CompoundTag()));
        a.putInt("Rot", rot);
        a.putInt("Preserve", preserve);
    }

    @Override
    public void load(CompoundTag a) {
        super.load(a);
        inventory.deserializeNBT(a.getCompound("Inventory"));
        if (a.contains("Cold")) cold.readFromNBT(a.getCompound("Cold"));
        rot = a.getInt("Rot");
        preserve = a.getInt("Preserve");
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