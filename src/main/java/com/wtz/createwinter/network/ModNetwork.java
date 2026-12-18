package com.wtz.createwinter.network;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.event.ExoServerEvents;
import com.wtz.createwinter.menu.ExoskeletonMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public class ModNetwork {
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(CreateWinter.asResource("main"), () -> "1", "1"::equals, "1"::equals);

    public static void register() {
        CHANNEL.registerMessage(0, OpenExoMenu.class, OpenExoMenu::encode, b -> new OpenExoMenu(b), OpenExoMenu::handle);
        CHANNEL.registerMessage(1, ArmMine.class, ArmMine::encode, b -> new ArmMine(b), ArmMine::handle);
        CHANNEL.registerMessage(2, SelectArm.class, SelectArm::encode, b -> new SelectArm(b), SelectArm::handle);
        CHANNEL.registerMessage(3, Jet.class, Jet::encode, b -> new Jet(b), Jet::handle);
        CHANNEL.registerMessage(4, SprayGun.class, SprayGun::encode, b -> new SprayGun(b), SprayGun::handle);
        CHANNEL.registerMessage(5, ToggleArms.class, ToggleArms::encode, b -> new ToggleArms(b), ToggleArms::handle);
    }

    public static class OpenExoMenu {
        public OpenExoMenu() {
        }

        public OpenExoMenu(FriendlyByteBuf a) {
        }

        public void encode(FriendlyByteBuf a) {
        }

        public static void handle(OpenExoMenu a, Supplier<NetworkEvent.Context> b) {
            NetworkEvent.Context c = b.get();
            c.enqueueWork(() -> {
                ServerPlayer d = c.getSender();
                if (d != null) ExoskeletonMenu.open(d);
            });
            c.setPacketHandled(true);
        }
    }

    public static class ArmMine {
        public final BlockPos a;
        public final int b;

        public ArmMine(BlockPos a, int b) {
            this.a = a;
            this.b = b;
        }

        public ArmMine(FriendlyByteBuf a) {
            this.a = a.readBlockPos();
            b = a.readVarInt();
        }

        public void encode(FriendlyByteBuf a) {
            a.writeBlockPos(this.a);
            a.writeVarInt(b);
        }

        public static void handle(ArmMine a, Supplier<NetworkEvent.Context> b) {
            NetworkEvent.Context c = b.get();
            c.enqueueWork(() -> {
                ServerPlayer d = c.getSender();
                if (d != null) ExoServerEvents.armMine(d, a.a, a.b);
            });
            c.setPacketHandled(true);
        }
    }

    public static class SelectArm {
        public final int a;

        public SelectArm(int a) {
            this.a = a;
        }

        public SelectArm(FriendlyByteBuf a) {
            this.a = a.readVarInt();
        }

        public void encode(FriendlyByteBuf a) {
            a.writeVarInt(this.a);
        }

        public static void handle(SelectArm a, Supplier<NetworkEvent.Context> b) {
            NetworkEvent.Context c = b.get();
            c.enqueueWork(() -> {
                ServerPlayer d = c.getSender();
                if (d != null) ExoServerEvents.selectArm(d, a.a);
            });
            c.setPacketHandled(true);
        }
    }

    public static class Jet {
        public final boolean a;

        public Jet(boolean a) {
            this.a = a;
        }

        public Jet(FriendlyByteBuf a) {
            this.a = a.readBoolean();
        }

        public void encode(FriendlyByteBuf a) {
            a.writeBoolean(this.a);
        }

        public static void handle(Jet a, Supplier<NetworkEvent.Context> b) {
            NetworkEvent.Context c = b.get();
            c.enqueueWork(() -> {
                ServerPlayer d = c.getSender();
                if (d != null) ExoServerEvents.jet(d, a.a);
            });
            c.setPacketHandled(true);
        }
    }

    public static class ToggleArms {
        public final boolean a;

        public ToggleArms(boolean a) {
            this.a = a;
        }

        public ToggleArms(FriendlyByteBuf a) {
            this.a = a.readBoolean();
        }

        public void encode(FriendlyByteBuf a) {
            a.writeBoolean(this.a);
        }

        public static void handle(ToggleArms a, Supplier<NetworkEvent.Context> b) {
            NetworkEvent.Context c = b.get();
            c.enqueueWork(() -> {
                ServerPlayer d = c.getSender();
                if (d != null) ExoServerEvents.toggleArms(d, a.a);
            });
            c.setPacketHandled(true);
        }
    }

    public static class SprayGun {
        public SprayGun() {
        }

        public SprayGun(FriendlyByteBuf a) {
        }

        public void encode(FriendlyByteBuf a) {
        }

        public static void handle(SprayGun a, Supplier<NetworkEvent.Context> b) {
            NetworkEvent.Context c = b.get();
            c.enqueueWork(() -> {
                ServerPlayer d = c.getSender();
                if (d != null) ExoServerEvents.sprayGun(d);
            });
            c.setPacketHandled(true);
        }
    }
}