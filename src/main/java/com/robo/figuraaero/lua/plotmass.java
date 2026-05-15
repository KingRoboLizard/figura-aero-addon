package com.robo.figuraaero.lua;

import dev.ryanhcode.sable.physics.config.block_properties.PhysicsBlockPropertyHelper;
import dev.ryanhcode.sable.sublevel.plot.LevelPlot;
import dev.ryanhcode.sable.sublevel.plot.PlotChunkHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

public class plotmass {
    public static double computeApproximateMass(LevelPlot plot) {
        double totalMass = 0.0;

        Level level = plot.getSubLevel().getLevel();

        for (PlotChunkHolder holder : plot.getLoadedChunks()) {
            LevelChunk chunk = holder.getChunk();
            if (chunk == null)
                continue;

            LevelChunkSection[] sections = chunk.getSections();

            for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
                LevelChunkSection section = sections[sectionIndex];
                if (section == null || section.hasOnlyAir())
                    continue;

                int sectionY = chunk.getSectionYFromSectionIndex(sectionIndex);

                for (int x = 0; x < 16; x++) {
                    for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {

                            BlockState state = section.getBlockState(x, y, z);
                            if (state.isAir())
                                continue;

                            int worldX = (chunk.getPos().x << 4) + x;
                            int worldY = (sectionY << 4) + y;
                            int worldZ = (chunk.getPos().z << 4) + z;

                            BlockPos pos = new BlockPos(worldX, worldY, worldZ);

                            totalMass += PhysicsBlockPropertyHelper.getMass(level, pos, state);
                        }
                    }
                }
            }
        }

        return totalMass;
    }
}
