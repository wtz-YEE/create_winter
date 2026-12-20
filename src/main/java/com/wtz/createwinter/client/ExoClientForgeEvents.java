package com.wtz.createwinter.client;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.item.ColdAirGunItem;
import com.wtz.createwinter.item.ExoArmActions;
import com.wtz.createwinter.item.ExoData;
import com.wtz.createwinter.item.ExoModuleItem;
import com.wtz.createwinter.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = CreateWinter.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ExoClientForgeEvents {
    private static boolean climbing;
    private static boolean jetting;
    private static boolean wasUse;
    private static int selectedArm = -1;
    private static int lastSent = -2;

    public static int getSelectedArm() {
        return selectedArm;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent a) {
        if (a.phase != TickEvent.Phase.END) return;
        Minecraft b = Minecraft.getInstance();
        if (b.player == null) return;
        while (ExoClientEvents.KEY.consumeClick()) {
            ItemStack c = b.player.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
            if (ExoData.isExo(c)) ModNetwork.CHANNEL.sendToServer(new ModNetwork.OpenExoMenu());
        }
        while (ExoClientEvents.KEY_ARMS.consumeClick()) {
            ItemStack c = b.player.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
            if (ExoData.isExo(c)) {
                boolean d = !ExoData.isArmsEnabled(c);
                ExoData.setArmsEnabled(c, d);
                ModNetwork.CHANNEL.sendToServer(new ModNetwork.ToggleArms(d));
            }
        }
        handleSelection(b);
        handleClimb(b);
        handleJet(b);
        handleGun(b);
        ExoFirstPersonArm.tick(b);
        if (b.screen != null) return;
        ItemStack d = b.player.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isPowered(d) || !ExoData.isArmsEnabled(d) || !b.player.getMainHandItem().isEmpty()) return;
        if (b.options.keyAttack.isDown() && b.hitResult instanceof BlockHitResult e && e.getType() == HitResult.Type.BLOCK) {
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.ArmMine(e.getBlockPos(), selectedArm));
        }
    }

    private static void setSelected(int a) {
        selectedArm = a;
        if (a != lastSent) {
            lastSent = a;
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.SelectArm(a));
        }
    }

    private static void handleSelection(Minecraft a) {
        int clicks = 0;
        while (ExoClientEvents.KEY_SWITCH.consumeClick()) clicks++;
        ItemStack b = a.player.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isExo(b)) {
            setSelected(-1);
            return;
        }
        int c = ExoData.getArmCount(b);
        if (c <= 0) {
            setSelected(-1);
            return;
        }
        if (selectedArm < 0 || selectedArm >= c) selectedArm = 0;
        if (clicks > 0 && a.screen == null) selectedArm = (selectedArm + clicks) % c;
        setSelected(selectedArm);
    }

    private static void handleJet(Minecraft a) {
        ItemStack b = a.player.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        boolean c = false;
        if (ExoData.isPowered(b) && ExoData.hasModule(b, ExoModuleItem.ModuleType.JET) && a.screen == null && !a.player.isSpectator() && !a.player.getAbilities().flying) {
            if (a.options.keyJump.isDown() && !a.player.onGround()) {
                Vec3 d = a.player.getDeltaMovement();
                a.player.setDeltaMovement(d.x, Math.min(d.y + 0.10, 0.45), d.z);
                a.player.fallDistance = 0;
                c = true;
            }
        }
        if (c != jetting) {
            jetting = c;
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.Jet(c));
        }
    }

    private static void handleGun(Minecraft a) {
        boolean b = a.screen == null && a.options.keyUse.isDown();
        boolean c = b && !wasUse;
        wasUse = b;
        if (!c || a.screen != null) return;
        ItemStack d = a.player.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isPowered(d) || !ExoData.isArmsEnabled(d) || !a.player.getMainHandItem().isEmpty()) return;
        int e = selectedArm;
        if (e < 0 || e >= ExoData.getArmCount(d) || !ExoData.isColdAirGun(ExoData.getArm(d, e))) return;
        if (a.hitResult instanceof BlockHitResult) return;
        if (ColdAirGunItem.canSpray(a.player, ExoData.getArm(d, e))) ModNetwork.CHANNEL.sendToServer(new ModNetwork.SprayGun(e));
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock a) {
        if (!a.getLevel().isClientSide || a.getHand() != InteractionHand.MAIN_HAND) return;
        Player b = a.getEntity();
        if (!b.getMainHandItem().isEmpty()) return;
        ItemStack c = b.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isPowered(c) || !ExoData.isArmsEnabled(c)) return;
        int d = selectedArm;
        if (d < 0 || d >= ExoData.getArmCount(c)) return;
        BlockPos e = a.getPos();
        BlockState f = a.getLevel().getBlockState(e);
        if (f.isAir()) return;
        boolean g = b.isShiftKeyDown();
        if (g && com.wtz.createwinter.menu.MachineKind.of(f.getBlock()) != null) return;
        int h = ExoArmActions.flags(b, c, d, e, f, g);
        boolean i = g && ExoData.hasModule(c, ExoModuleItem.ModuleType.FLASK) && ExoData.getFlaskPremium(c) + ExoData.getFlaskChilled(c) + ExoData.getFlaskVodka(c) > 0;
        if (h == 0 && !i) return;
        Vec3 j = a.getHitVec().getLocation();
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.ArmUse(d, e, a.getFace().get3DDataValue(), (float) j.x, (float) j.y, (float) j.z, g));
        a.setCanceled(true);
        a.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static void handleClimb(Minecraft a) {
        ItemStack b = a.player.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        boolean c = ExoData.isPowered(b) && ExoData.isArmsEnabled(b) && ExoData.hasModule(b, ExoModuleItem.ModuleType.MOBILITY)
                && ExoData.findArmWith(b, s -> ExoData.isSticker(s)) >= 0
                && !a.player.isSpectator() && !a.player.getAbilities().flying;
        boolean d = false;
        if (c) {
            boolean e = a.options.keyShift.isDown();
            boolean f = a.options.keyUp.isDown();
            boolean g = a.options.keyJump.isDown();
            int sc = ExoData.countMatchingArms(b, ExoData::isSticker);
            double sm = 1.0 + 0.25 * Math.max(0, sc - 1);
            if (ExoData.hasCeilingContact(a.player) && !e) {
                d = true;
                Vec3 h = a.player.getDeltaMovement();
                a.player.setDeltaMovement(h.x, Math.max(h.y, 0.03 * sm), h.z);
                a.player.fallDistance = 0;
            } else if (ExoData.hasWallContact(a.player) && (!a.player.onGround() || g)) {
                if (f) {
                    d = true;
                    Vec3 h = a.player.getDeltaMovement();
                    a.player.setDeltaMovement(h.x, 0.22 * sm, h.z);
                } else if (e && !a.player.onGround()) {
                    d = true;
                    Vec3 h = a.player.getDeltaMovement();
                    a.player.setDeltaMovement(h.x, -0.22 * sm, h.z);
                } else if (!a.player.onGround()) {
                    d = true;
                    Vec3 h = a.player.getDeltaMovement();
                    a.player.setDeltaMovement(h.x, 0.0, h.z);
                }
                if (d) a.player.fallDistance = 0;
            }
        }
        if (d) {
            a.player.setNoGravity(true);
            climbing = true;
        } else if (climbing) {
            a.player.setNoGravity(false);
            climbing = false;
        }
    }
}