package com.robo.figuraaero.lua;

import java.util.HashMap;

import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.lua.api.entity.EntityAPI;
import org.figuramc.figura.lua.docs.LuaMetamethodDoc;
import org.figuramc.figura.lua.docs.LuaMetamethodDoc.LuaMetamethodOverload;
import org.figuramc.figura.lua.docs.LuaMethodDoc;
import org.figuramc.figura.lua.docs.LuaMethodOverload;
import org.figuramc.figura.lua.docs.LuaTypeDoc;
import org.figuramc.figura.math.matrix.FiguraMat4;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.figuramc.figura.math.vector.FiguraVec4;
import org.joml.Matrix4d;
import org.joml.Quaterniond;
import org.joml.Vector3d;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

@LuaWhitelist
@LuaTypeDoc(name = "SublevelAPI", value = "sublevel")
public class SubLevelAPI<T extends SubLevel> {
    SubLevel subLevel;

    public SubLevelAPI(SubLevel sublevel) {
        this.subLevel = sublevel;
    }

    public static SubLevelAPI<?> wrap(SubLevel s) {
        if (s == null)
            return null;
        return new SubLevelAPI<>(s);
    }

    @LuaWhitelist
    @LuaMethodDoc(value = "sublevel.get_bounds")
    public HashMap<String, Object> getBounds() {
        BoundingBox3dc boundingBox = subLevel.boundingBox();
        HashMap<String, Object> values = new HashMap<String, Object>();
        values.put("min", FiguraVec3.of(boundingBox.minX(), boundingBox.minY(), boundingBox.minZ()));
        values.put("max", FiguraVec3.of(boundingBox.maxX(), boundingBox.maxY(), boundingBox.maxZ()));
        return values;
    }

    @LuaWhitelist
    @LuaMethodDoc(value = "sublevel.get_mass_center")
    public FiguraVec3 getCenterOfMass() {
        Vector3d position = subLevel.logicalPose().position();
        return FiguraVec3.of(position.x, position.y, position.z);
    }

    @LuaWhitelist
    @LuaMethodDoc(value = "sublevel.get_pos")
    public FiguraVec3 getPos() {
        Vector3d position = subLevel.boundingBox().center();
        return FiguraVec3.of(position.x, position.y, position.z);
    }

    @LuaWhitelist
    @LuaMethodDoc(value = "sublevel.get_vel")
    public FiguraVec3 getVel() {
        Vector3d velocity = new Vector3d();
        Sable.HELPER.getVelocity(Minecraft.getInstance().level, subLevel, velocity);
        return FiguraVec3.of(velocity.x, velocity.y, velocity.z);
    }

    @LuaWhitelist
    @LuaMethodDoc(value = "sublevel.get_quat")
    public FiguraVec4 getQuat() {
        Quaterniond quat = subLevel.logicalPose().orientation();
        return FiguraVec4.of(quat.x, quat.y, quat.z, quat.w);
    }

    @LuaWhitelist
    @LuaMethodDoc(value = "sublevel.get_mat")
    public FiguraMat4 getMat() {
        Matrix4d mat = subLevel.logicalPose().orientation().get(new Matrix4d());
        mat.translate(subLevel.logicalPose().position());
        return new FiguraMat4().set(mat);
    }

    @LuaWhitelist
    @LuaMethodDoc(overloads = { @LuaMethodOverload(argumentTypes = { FiguraVec3.class }, argumentNames = { "pos" }) }, value = "sublevel.to_world")
    public FiguraVec3 toWorld(FiguraVec3 in) {
        Vec3 pos = subLevel.logicalPose().transformPosition(new Vec3(in.x, in.y, in.z));
        return FiguraVec3.of(pos.x, pos.y, pos.z);
    }

    @LuaWhitelist
    @LuaMethodDoc(overloads = { @LuaMethodOverload(argumentTypes = { FiguraVec3.class }, argumentNames = { "pos" }) }, value = "sublevel.to_plot")
    public FiguraVec3 toPlot(FiguraVec3 in) {
        Vec3 pos = subLevel.logicalPose().transformPositionInverse(new Vec3(in.x, in.y, in.z));
        return FiguraVec3.of(pos.x, pos.y, pos.z);
    }

    @LuaWhitelist
    @LuaMethodDoc(value = "sublevel.get_mass")
    public double getMass() {
        return plotmass.computeApproximateMass(subLevel.getPlot());
    }

    @LuaWhitelist
    @LuaMethodDoc(value = "sublevel.get_uuid")
    public String getUUID() {
        return subLevel.getUniqueId().toString();
    }

    @LuaWhitelist
    @LuaMethodDoc(value = "sublevel.get_name")
    public String getName() {
        return subLevel.getName();
    }

    @LuaWhitelist
    @LuaMetamethodDoc(overloads = @LuaMetamethodOverload(types = { String.class, EntityAPI.class }))
    public String __tostring() {
        return toString();
    }

    @Override
    public String toString() {
        return subLevel.getName() + " (" + subLevel.getUniqueId() + ")";
    }
}