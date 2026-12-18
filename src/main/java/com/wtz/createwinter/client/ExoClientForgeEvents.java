package com.wtz.createwinter.client;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.item.ColdAirGunItem;
import com.wtz.createwinter.item.ExoArmActions;
import com.wtz.createwinter.item.ExoData;
import com.wtz.createwinter.item.ExoModuleItem;
import com.wtz.createwinter.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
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
        if (!ExoData.isExo(b) || a.screen != null || !(a.hitResult instanceof BlockHitResult c) || c.getType() != HitResult.Type.BLOCK) {
            setSelected(-1);
            return;
        }
        BlockPos d = c.getBlockPos();
        BlockState e = a.level.getBlockState(d);
        if (e.isAir() || e.getDestroySpeed(a.level, d) < 0) {
            setSelected(-1);
            return;
        }
        boolean f = a.options.keyShift.isDown();
        List<Integer> g = ExoArmActions.hudCandidates(a.player, b, d, e, f);
        if (g.isEmpty()) {
            setSelected(-1);
            return;
        }
        boolean h = clicks > 0;
        if (h) {
            int i = g.indexOf(selectedArm);
            int k = (i + clicks) % g.size();
            selectedArm = g.get(k < 0 ? k + g.size() : k);
        } else if (!g.contains(selectedArm)) {
            selectedArm = g.get(0);
        }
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
        int e = selectedArm >= 0 && selectedArm < ExoData.getArmCount(d) && ExoData.isColdAirGun(ExoData.getArm(d, selectedArm)) ? selectedArm : ExoData.findArmWith(d, s -> ExoData.isColdAirGun(s));
        if (e < 0) return;
        if (a.hitResult instanceof BlockHitResult f && f.getType() == HitResult.Type.BLOCK && selectedArm >= 0 && selectedArm != e) return;
        if (ColdAirGunItem.canSpray(a.player, ExoData.getArm(d, e))) ModNetwork.CHANNEL.sendToServer(new ModNetwork.SprayGun());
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
            if (ExoData.hasCeilingContact(a.player) && !e) {
                d = true;
                Vec3 h = a.player.getDeltaMovement();
                a.player.setDeltaMovement(h.x, Math.max(h.y, 0.03), h.z);
                a.player.fallDistance = 0;
            } else if (ExoData.hasWallContact(a.player) && (!a.player.onGround() || g)) {
                if (f) {
                    d = true;
                    Vec3 h = a.player.getDeltaMovement();
                    a.player.setDeltaMovement(h.x, 0.22, h.z);
                } else if (e && !a.player.onGround()) {
                    d = true;
                    Vec3 h = a.player.getDeltaMovement();
                    a.player.setDeltaMovement(h.x, -0.22, h.z);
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