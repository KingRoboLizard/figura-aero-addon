package com.robo.figuraaero.lua;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.lua.docs.LuaMethodDoc;
import org.figuramc.figura.lua.docs.LuaTypeDoc;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.joml.Vector3d;

import com.robo.figuraaero.figuraaero;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.ClientSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.figuramc.figura.lua.docs.LuaMethodOverload;

@LuaWhitelist
@LuaTypeDoc(name = "AeroAPI", value = "aero")
public class AeroAPI {
    public AeroAPI(Avatar avatar) {

    }

    @LuaWhitelist
    @LuaMethodDoc("aero.get_current_sublevel")
    public static SubLevelAPI<?> getCurrentSublevel() {
        SubLevel subLevel = Sable.HELPER.getTrackingOrVehicleSubLevel(Minecraft.getInstance().player);
        return SubLevelAPI.wrap(subLevel);
    }

    @LuaWhitelist
    @LuaMethodDoc("aero.get_last_sublevel")
    public static SubLevelAPI<?> getLastSublevel() {
        SubLevel subLevel = Sable.HELPER.getLastTrackingSubLevel(Minecraft.getInstance().player);
        return SubLevelAPI.wrap(subLevel);
    }

    @LuaWhitelist
    @LuaMethodDoc("aero.get_targeted_sublevel")
    public static SubLevelAPI<?> getTargetedSublevel() {
        LocalPlayer player = Minecraft.getInstance().player;
        final HitResult res = player.pick(100.0, 1.0f, true);
        if (res instanceof final BlockHitResult blockHitResult) {
            final SubLevel containing = Sable.HELPER.getContainingClient(blockHitResult.getBlockPos());
            if (containing != null) {
                return SubLevelAPI.wrap(containing);
            }
        }

        return null;
    }

    @LuaWhitelist
    @LuaMethodDoc("aero.get_all_sublevels")
    public static List<SubLevelAPI<?>> getAllSublevels() {
        LocalPlayer player = Minecraft.getInstance().player;
        List<SubLevel> sourceSubLevels = (List<SubLevel>) ClientSubLevelContainer.getContainer(player.level()).getAllSubLevels();
        List<SubLevelAPI<?>> subLevels = new ArrayList<>();
        sourceSubLevels.forEach(s -> subLevels.add(SubLevelAPI.wrap(s)));
        return subLevels;
    }

    @LuaWhitelist
    @LuaMethodDoc("aero.get_closest_sublevel")
    public static SubLevelAPI<?> getNearestSublevel() {
        LocalPlayer player = Minecraft.getInstance().player;
        List<SubLevel> subLevels = (List<SubLevel>) ClientSubLevelContainer.getContainer(player.level()).getAllSubLevels();

        double closestDist = Double.MAX_VALUE;
        SubLevel closest = null;
        Vec3 playerPos = player.position();
        Vector3d playerPosVector3d = new Vector3d(playerPos.x, playerPos.y, playerPos.z);
        for (SubLevel sublevel : subLevels) {
            new Vector3d();
            if (playerPosVector3d.sub(sublevel.logicalPose().position()).lengthSquared() < closestDist) {
                closest = sublevel;
            }
        }

        return SubLevelAPI.wrap(closest);
    }

    @LuaWhitelist
    @LuaMethodDoc(overloads = { @LuaMethodOverload(argumentTypes = { Double.class }, argumentNames = { "radius" }) }, value = "aero.get_nearby_sublevels")
    public static List<SubLevelAPI<?>> getNearbySublevels(double radius) {
        LocalPlayer player = Minecraft.getInstance().player;
        Iterable<SubLevel> rawSubLevels = Sable.HELPER.getAllIntersecting(Minecraft.getInstance().level, new BoundingBox3d(player.getBoundingBox().inflate(radius)));
        List<SubLevelAPI<?>> subLevels = new ArrayList<>();
        rawSubLevels.forEach(s -> subLevels.add(SubLevelAPI.wrap(s)));

        return subLevels;
    }

    @LuaWhitelist
    @LuaMethodDoc(overloads = { @LuaMethodOverload(argumentTypes = { String.class }, argumentNames = { "uuid" }) }, value = "aero.get_sublevel")
    public static SubLevelAPI<?> getSublevel(String uuid) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (SubLevelContainer.getContainer(player.level()) != null) {
            SubLevel sublevel = SubLevelContainer.getContainer(player.level()).getSubLevel(UUID.fromString(uuid));
            if (sublevel != null)
                return SubLevelAPI.wrap(sublevel);
        }

        return null;
    }

    @LuaWhitelist
    @LuaMethodDoc(overloads = { @LuaMethodOverload(argumentTypes = { FiguraVec3.class }, argumentNames = { "pos" }) }, value = "aero.get_block_sublevel")
    public static SubLevelAPI<?> getBlockSublevel(FiguraVec3 pos) {
        return SubLevelAPI.wrap(Sable.HELPER.getContainingClient(new BlockPos((int) Math.floor(pos.x), (int) Math.floor(pos.y), (int) Math.floor(pos.z))));
    }

    @LuaWhitelist
    @LuaMethodDoc(overloads = { @LuaMethodOverload(argumentTypes = { FiguraVec3.class }, argumentNames = { "pos" }) }, value = "aero.get_block_owned_sublevel")
    public static SubLevelAPI<?> getBlockOwnedSublevel(FiguraVec3 pos) {
        BlockEntity entity = Minecraft.getInstance().level.getBlockEntity(new BlockPos((int) Math.floor(pos.x), (int) Math.floor(pos.y), (int) Math.floor(pos.z)));
        return SubLevelAPI.wrap(Sable.HELPER.getContaining(entity));
    }

    @Override
    public String toString() {
        return figuraaero.PLUGIN_ID;
    }
}
