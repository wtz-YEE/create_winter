package com.wtz.createwinter.block;

import com.wtz.createwinter.item.ColdAirGunItem;
import com.wtz.createwinter.item.ExoData;
import com.wtz.createwinter.item.PortableColdAirTankItem;
import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class ColdAirChargerBlock extends BaseEntityBlock {
    public ColdAirChargerBlock(Properties a) {
        super(a);
    }

    @Override
    public RenderShape getRenderShape(BlockState a) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos a, BlockState b) {
        return new ColdAirChargerBlockEntity(a, b);
    }

    @Override
    public InteractionResult use(BlockState a, Level b, BlockPos c, Player d, InteractionHand e, BlockHitResult f) {
        BlockEntity g = b.getBlockEntity(c);
        if (!(g instanceof ColdAirChargerBlockEntity h)) return InteractionResult.PASS;
        ItemStack i = d.getItemInHand(e);
        if (i.is(ModBlocks.COLD_AIR_BUCKET.get())) {
            FluidStack j = new FluidStack(ModFluids.COLD_AIR.get(), 1000);
            if (h.getTank().fill(j, IFluidHandler.FluidAction.SIMULATE) < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.getTank().fill(j, IFluidHandler.FluidAction.EXECUTE);
                ItemStack k = new ItemStack(Items.BUCKET);
                if (!d.getAbilities().instabuild) {
                    if (i.getCount() == 1) d.setItemInHand(e, k);
                    else {
                        i.shrink(1);
                        if (!d.getInventory().add(k)) d.drop(k, false);
                    }
                }
                b.playSound(null, c, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (i.is(Items.BUCKET)) {
            if (h.getColdAir() < 1000) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.drainColdAir(1000);
                ItemStack l = new ItemStack(ModBlocks.COLD_AIR_BUCKET.get());
                if (!d.getAbilities().instabuild) {
                    if (i.getCount() == 1) d.setItemInHand(e, l);
                    else {
                        i.shrink(1);
                        if (!d.getInventory().add(l)) d.drop(l, false);
                    }
                }
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 1f, 1.1f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (i.getItem() instanceof ColdAirGunItem) {
            int o = Math.min(h.getColdAir(), ColdAirGunItem.CAPACITY - ColdAirGunItem.getColdAir(i));
            if (o <= 0) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.drainColdAir(o);
                ColdAirGunItem.addColdAir(i, o);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 0.8f, 1.4f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (i.getItem() instanceof PortableColdAirTankItem) {
            int o = Math.min(h.getColdAir(), PortableColdAirTankItem.CAPACITY - PortableColdAirTankItem.getColdAir(i));
            if (o <= 0) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.drainColdAir(o);
                PortableColdAirTankItem.setColdAir(i, PortableColdAirTankItem.getColdAir(i) + o);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 0.8f, 1.4f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (ExoData.isExo(i)) {
            int o = Math.min(h.getColdAir(), ExoData.getCapacity(i) - ExoData.getColdAir(i));
            if (o <= 0) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.drainColdAir(o);
                ExoData.setColdAir(i, ExoData.getColdAir(i) + o);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 0.8f, 1.4f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        if (i.isEmpty()) {
            ItemStack m = d.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
            if (!ExoData.isExo(m)) return InteractionResult.PASS;
            int n = Math.min(h.getColdAir(), ExoData.getCapacity(m) - ExoData.getColdAir(m));
            if (n <= 0) return InteractionResult.PASS;
            if (!b.isClientSide) {
                h.drainColdAir(n);
                ExoData.setColdAir(m, ExoData.getColdAir(m) + n);
                d.getInventory().setChanged();
                b.playSound(null, c, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 0.8f, 1.4f);
            }
            return InteractionResult.sidedSuccess(b.isClientSide);
        }
        return InteractionResult.PASS;
    }
}