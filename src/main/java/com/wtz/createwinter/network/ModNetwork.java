package com.wtz.createwinter.network;

import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.event.ColdClientData;
import com.wtz.createwinter.event.ExoServerEvents;
import com.wtz.createwinter.menu.ExoskeletonMenu;
import com.wtz.createwinter.menu.MachineActions;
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
        CHANNEL.registerMessage(6, ColdSync.class, ColdSync::encode, b -> new ColdSync(b), ColdSync::handle);
        CHANNEL.registerMessage(7, ArmUse.class, ArmUse::encode, ArmUse::decode, ArmUse::handle);
        CHANNEL.registerMessage(8, MachineAction.class, MachineAction::encode, MachineAction::decode, MachineAction::handle);
    }

    public static class ColdSync {
        public final float a;
        public final boolean b;
        public final boolean c;

        public ColdSync(float a, boolean b, boolean c) {
            this.a = a;
            this.b = b;
            this.c = c;
        }

        public ColdSync(FriendlyByteBuf a) {
            this.a = a.readFloat();
            b = a.readBoolean();
            c = a.readBoolean();
        }

        public void encode(FriendlyByteBuf a) {
            a.writeFloat(this.a);
            a.writeBoolean(b);
            a.writeBoolean(c);
        }

        public static void handle(ColdSync a, Supplier<NetworkEvent.Context> b) {
            NetworkEvent.Context c = b.get();
            c.enqueueWork(() -> ColdClientData.set(a.a, a.b, a.c));
            c.setPacketHandled(true);
        }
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
        public final int a;

        public SprayGun(int a) {
            this.a = a;
        }

        public SprayGun(FriendlyByteBuf a) {
            this.a = a.readVarInt();
        }

        public void encode(FriendlyByteBuf a) {
            a.writeVarInt(this.a);
        }

        public static void handle(SprayGun a, Supplier<NetworkEvent.Context> b) {
            NetworkEvent.Context c = b.get();
            c.enqueueWork(() -> {
                ServerPlayer d = c.getSender();
                if (d != null) ExoServerEvents.sprayGun(d, a.a);
            });
            c.setPacketHandled(true);
        }
    }

    public static class ArmUse {
        public final int a;
        public final BlockPos b;
        public final int c;
        public final float d;
        public final float e;
        public final float f;
        public final boolean g;

        public ArmUse(int a, BlockPos b, int c, float d, float e, float f, boolean g) {
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.e = e;
            this.f = f;
            this.g = g;
        }

        public static ArmUse decode(FriendlyByteBuf a) {
            return new ArmUse(a.readVarInt(), a.readBlockPos(), a.readVarInt(), a.readFloat(), a.readFloat(), a.readFloat(), a.readBoolean());
        }

        public void encode(FriendlyByteBuf a) {
            a.writeVarInt(this.a);
            a.writeBlockPos(this.b);
            a.writeVarInt(this.c);
            a.writeFloat(this.d);
            a.writeFloat(this.e);
            a.writeFloat(this.f);
            a.writeBoolean(this.g);
        }

        public static void handle(ArmUse a, Supplier<NetworkEvent.Context> b) {
            NetworkEvent.Context c = b.get();
            c.enqueueWork(() -> {
                ServerPlayer d = c.getSender();
                if (d != null) ExoServerEvents.armUse(d, a.a, a.b, a.c, a.d, a.e, a.f, a.g);
            });
            c.setPacketHandled(true);
        }
    }

    public static class MachineAction {
        public final BlockPos a;
        public final int b;

        public MachineAction(BlockPos a, int b) {
            this.a = a;
            this.b = b;
        }

        public static MachineAction decode(FriendlyByteBuf a) {
            return new MachineAction(a.readBlockPos(), a.readVarInt());
        }

        public void encode(FriendlyByteBuf a) {
            a.writeBlockPos(this.a);
            a.writeVarInt(this.b);
        }

        public static void handle(MachineAction a, Supplier<NetworkEvent.Context> b) {
            NetworkEvent.Context c = b.get();
            c.enqueueWork(() -> {
                ServerPlayer d = c.getSender();
                if (d != null) MachineActions.handle(d, a.a, a.b);
            });
            c.setPacketHandled(true);
        }
    }
}
