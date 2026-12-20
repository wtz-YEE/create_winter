package com.wtz.createwinter.item;

import com.wtz.createwinter.entity.ColdAirHovercraft;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public class WinterVehicleItem extends Item {
    private final RegistryObject<? extends EntityType<? extends ColdAirHovercraft>> type;
    private final String id;

    public WinterVehicleItem(RegistryObject<? extends EntityType<? extends ColdAirHovercraft>> a, Properties b) {
        super(b);
        type = a;
        id = a.getId().getPath();
    }

    @Override
    public void appendHoverText(ItemStack a, Level b, List<Component> c, TooltipFlag d) {
        c.add(Component.translatable("item.create_winter." + id + ".desc").withStyle(ChatFormatting.GRAY));
        c.add(Component.translatable("item.create_winter." + id + ".desc2").withStyle(ChatFormatting.AQUA));
    }

    private void spawn(ServerLevel a, Player b, Vec3 c, ItemStack d) {
        ColdAirHovercraft e = type.get().create(a);
        if (e == null) return;
        e.moveTo(c.x, c.y, c.z, b.getYRot(), 0);
        e.setYRot(b.getYRot());
        e.yRotO = b.getYRot();
        a.addFreshEntity(e);
        if (!b.getAbilities().instabuild) d.shrink(1);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level a, Player b, InteractionHand c) {
        ItemStack d = b.getItemInHand(c);
        if (a instanceof ServerLevel e) {
            Vec3 f = b.position().add(b.getLookAngle().scale(2.0));
            spawn(e, b, f, d);
        }
        return InteractionResultHolder.sidedSuccess(d, a.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext a) {
        Player b = a.getPlayer();
        if (b == null) return InteractionResult.PASS;
        if (a.getLevel() instanceof ServerLevel c) {
            Vec3 d = Vec3.atBottomCenterOf(a.getClickedPos().relative(a.getClickedFace()));
            spawn(c, b, d, a.getItemInHand());
        }
        return InteractionResult.sidedSuccess(a.getLevel().isClientSide);
    }
}
