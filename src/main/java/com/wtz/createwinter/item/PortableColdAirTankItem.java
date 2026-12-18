package com.wtz.createwinter.item;

import com.wtz.createwinter.registry.ModFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

import javax.annotation.Nullable;
import java.util.List;

public class PortableColdAirTankItem extends Item {
    public static final int CAPACITY = 8000;

    public PortableColdAirTankItem(Properties a) {
        super(a);
    }

    public static int getColdAir(ItemStack a) {
        return a.getOrCreateTag().getInt("ColdAir");
    }

    public static void setColdAir(ItemStack a, int b) {
        a.getOrCreateTag().putInt("ColdAir", Mth.clamp(b, 0, CAPACITY));
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("tooltip.create_winter.portable_tank.cold", getColdAir(a), CAPACITY).withStyle(ChatFormatting.AQUA));
        c.add(Component.translatable("tooltip.create_winter.portable_tank.help").withStyle(ChatFormatting.GRAY));
    }

    private static boolean chargeExo(Level a, Player b, ItemStack c) {
        ItemStack d = b.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isExo(d)) return false;
        int e = Math.min(Math.min(getColdAir(c), ExoData.getCapacity(d) - ExoData.getColdAir(d)), 1000);
        if (e <= 0) return false;
        if (!a.isClientSide) {
            setColdAir(c, getColdAir(c) - e);
            ExoData.setColdAir(d, ExoData.getColdAir(d) + e);
            b.getInventory().setChanged();
            a.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.7f, 1.4f);
        }
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext a) {
        Player b = a.getPlayer();
        if (b == null) return InteractionResult.PASS;
        if (b.isShiftKeyDown()) {
            return chargeExo(a.getLevel(), b, a.getItemInHand()) ? InteractionResult.sidedSuccess(a.getLevel().isClientSide) : InteractionResult.PASS;
        }
        BlockEntity c = a.getLevel().getBlockEntity(a.getClickedPos());
        if (c == null) return InteractionResult.PASS;
        IFluidHandler d = c.getCapability(ForgeCapabilities.FLUID_HANDLER, a.getClickedFace()).orElse(null);
        if (d == null) return InteractionResult.PASS;
        ItemStack e = a.getItemInHand();
        int f = Math.min(1000, CAPACITY - getColdAir(e));
        if (f <= 0) return InteractionResult.PASS;
        FluidStack g = d.drain(f, IFluidHandler.FluidAction.SIMULATE);
        if (g.isEmpty() || g.getFluid() != ModFluids.COLD_AIR.get()) return InteractionResult.PASS;
        if (a.getLevel().isClientSide) return InteractionResult.SUCCESS;
        FluidStack h = d.drain(Math.min(f, g.getAmount()), IFluidHandler.FluidAction.EXECUTE);
        if (h.isEmpty()) return InteractionResult.PASS;
        setColdAir(e, getColdAir(e) + h.getAmount());
        a.getLevel().playSound(null, a.getClickedPos(), SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 0.8f, 1.2f);
        return InteractionResult.sidedSuccess(false);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        if (b.isShiftKeyDown() && chargeExo(a, b, d)) return InteractionResultHolder.sidedSuccess(d, a.isClientSide);
        return InteractionResultHolder.pass(d);
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack a, @Nullable CompoundTag b) {
        return new Provider(a);
    }

    private static class Provider implements ICapabilityProvider, IFluidHandlerItem {
        private final ItemStack stack;

        Provider(ItemStack a) {
            stack = a;
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> a, @Nullable Direction b) {
            return a == ForgeCapabilities.FLUID_HANDLER_ITEM ? LazyOptional.of(() -> this).cast() : LazyOptional.empty();
        }

        @Override
        public ItemStack getContainer() {
            return stack;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int a) {
            int b = getColdAir(stack);
            return b <= 0 ? FluidStack.EMPTY : new FluidStack(ModFluids.COLD_AIR.get(), b);
        }

        @Override
        public int getTankCapacity(int a) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int a, FluidStack b) {
            return b.getFluid() == ModFluids.COLD_AIR.get();
        }

        @Override
        public int fill(FluidStack a, FluidAction b) {
            if (a.isEmpty() || a.getFluid() != ModFluids.COLD_AIR.get()) return 0;
            int c = Math.min(a.getAmount(), CAPACITY - getColdAir(stack));
            if (c <= 0) return 0;
            if (b.execute()) setColdAir(stack, getColdAir(stack) + c);
            return c;
        }

        @Override
        public FluidStack drain(FluidStack a, FluidAction b) {
            if (a.isEmpty() || a.getFluid() != ModFluids.COLD_AIR.get()) return FluidStack.EMPTY;
            return drain(a.getAmount(), b);
        }

        @Override
        public FluidStack drain(int a, FluidAction b) {
            int c = Math.min(a, getColdAir(stack));
            if (c <= 0) return FluidStack.EMPTY;
            if (b.execute()) setColdAir(stack, getColdAir(stack) - c);
            return new FluidStack(ModFluids.COLD_AIR.get(), c);
        }
    }
}