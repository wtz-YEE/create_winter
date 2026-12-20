package com.wtz.createwinter.entity;

import com.wtz.createwinter.registry.ModBlocks;
import com.wtz.createwinter.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class IceSled extends ColdAirHovercraft {
    private static final EntityDataAccessor<Boolean> CHEST = SynchedEntityData.defineId(IceSled.class, EntityDataSerializers.BOOLEAN);
    private final NonNullList<ItemStack> cargo = NonNullList.withSize(27, ItemStack.EMPTY);

    public IceSled(EntityType<?> a, Level b) {
        super(a, b);
    }

    public IceSled(Level a, double b, double c, double d) {
        this(ModEntities.ICE_SLED.get(), a);
        setPos(b, c, d);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CHEST, false);
    }

    public boolean hasChest() {
        return entityData.get(CHEST);
    }

    public void setChest(boolean a) {
        entityData.set(CHEST, a);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag a) {
        super.readAdditionalSaveData(a);
        setChest(a.getBoolean("Chest"));
        for (int i = 0; i < cargo.size(); i++) cargo.set(i, ItemStack.EMPTY);
        ListTag b = a.getList("Cargo", 10);
        for (int i = 0; i < b.size() && i < cargo.size(); i++) cargo.set(i, ItemStack.of(b.getCompound(i)));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag a) {
        super.addAdditionalSaveData(a);
        a.putBoolean("Chest", hasChest());
        ListTag b = new ListTag();
        for (ItemStack c : cargo) b.add(c.save(new CompoundTag()));
        a.put("Cargo", b);
    }

    private boolean onIce() {
        BlockPos a = blockPosition().below();
        BlockState b = level().getBlockState(a);
        return b.is(Blocks.ICE) || b.is(Blocks.PACKED_ICE) || b.is(Blocks.BLUE_ICE) || b.is(Blocks.FROSTED_ICE) || b.is(Blocks.SNOW_BLOCK) || b.is(Blocks.SNOW) || b.is(Blocks.POWDER_SNOW) || b.is(ModBlocks.ICE_BRICKS.get()) || b.is(ModBlocks.FROST_BRICKS.get());
    }

    @Override
    protected double topSpeed(boolean a) {
        if (!a) return onIce() ? 0.20 : 0.14;
        return onIce() ? 0.86 : 0.55;
    }

    @Override
    protected double accelStep(boolean a) {
        if (!a) return 0.04;
        return onIce() ? 0.16 : 0.09;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || !hasChest()) return;
        if (tickCount % 5 != 0) return;
        for (ItemEntity a : level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(1.6), x -> x.isAlive() && !x.getItem().isEmpty())) {
            ItemStack b = insert(a.getItem().copy());
            if (b.isEmpty()) a.discard();
            else a.setItem(b);
        }
    }

    private ItemStack insert(ItemStack a) {
        ItemStack b = a.copy();
        for (int i = 0; i < cargo.size() && !b.isEmpty(); i++) {
            ItemStack c = cargo.get(i);
            if (c.isEmpty()) {
                int d = Math.min(b.getCount(), b.getMaxStackSize());
                ItemStack e = b.copy();
                e.setCount(d);
                cargo.set(i, e);
                b.shrink(d);
            } else if (ItemStack.isSameItemSameTags(c, b) && c.getCount() < c.getMaxStackSize()) {
                int d = Math.min(b.getCount(), c.getMaxStackSize() - c.getCount());
                c.grow(d);
                b.shrink(d);
            }
        }
        return b;
    }

    @Override
    public InteractionResult interact(Player a, InteractionHand b) {
        ItemStack c = a.getItemInHand(b);
        if (c.is(Items.CHEST) && !hasChest()) {
            if (!level().isClientSide) {
                setChest(true);
                if (!a.getAbilities().instabuild) c.shrink(1);
                a.getInventory().setChanged();
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.NEUTRAL, 1f, 1f);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (a.isShiftKeyDown() && hasChest() && c.isEmpty()) {
            if (!level().isClientSide) {
                for (int i = 0; i < cargo.size(); i++) {
                    ItemStack d = cargo.get(i);
                    if (d.isEmpty()) continue;
                    if (!a.getInventory().add(d.copy())) a.drop(d.copy(), false);
                    cargo.set(i, ItemStack.EMPTY);
                }
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.8f, 1.2f);
                a.getInventory().setChanged();
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.interact(a, b);
    }

    protected ItemStack dropStack() {
        return new ItemStack(ModBlocks.ICE_SLED.get());
    }

    @Override
    public boolean hurt(DamageSource a, float b) {
        if (level().isClientSide || isInvulnerableTo(a)) return false;
        if (b <= 0 || !getPassengers().isEmpty()) return false;
        if (!(a.getEntity() instanceof Player)) return false;
        discard();
        Block.popResource(level(), blockPosition(), dropStack());
        if (hasChest()) Block.popResource(level(), blockPosition(), new ItemStack(Items.CHEST));
        for (ItemStack c : cargo) {
            if (!c.isEmpty()) Block.popResource(level(), blockPosition(), c);
        }
        return true;
    }
}