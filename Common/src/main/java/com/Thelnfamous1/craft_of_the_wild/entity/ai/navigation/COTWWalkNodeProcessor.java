package com.Thelnfamous1.craft_of_the_wild.entity.ai.navigation;

import com.Thelnfamous1.craft_of_the_wild.mixin.WalkNodeEvaluatorAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Credit: <a href="https://github.com/BobMowzie/MowziesMobs/blob/master/src/main/java/com/bobmowzie/mowziesmobs/server/ai/MMWalkNodeProcessor.java">Mowzie's Mobs</a>
 */
public class COTWWalkNodeProcessor extends WalkNodeEvaluator {

    @Override
    public Node getStart() {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        AABB boundingBox = this.mob.getBoundingBox();
        int y = (int) boundingBox.minY;
        BlockState blockState = this.currentContext.getBlockState(mutableBlockPos.set(this.mob.getX(), y, this.mob.getZ()));
        BlockPos blockPos;
        if (!this.mob.canStandOnFluid(blockState.getFluidState())) {
            if (this.canFloat() && this.mob.isInWater()) {
                while(true) {
                    if (!blockState.is(Blocks.WATER) && blockState.getFluidState() != Fluids.WATER.getSource(false)) {
                        --y;
                        break;
                    }

                    ++y;
                    blockState = this.currentContext.getBlockState(mutableBlockPos.set(this.mob.getX(), y, this.mob.getZ()));
                }
            } else if (this.mob.onGround()) {
                y = Mth.floor(boundingBox.minY + 0.5);
            } else {
                //noinspection StatementWithEmptyBody
                for(blockPos = this.mob.blockPosition();
                    (this.currentContext.getBlockState(blockPos).isAir()
                            || this.currentContext.getBlockState(blockPos).isPathfindable(PathComputationType.LAND))
                            && blockPos.getY() > this.mob.level().getMinBuildHeight();
                    blockPos = blockPos.below()) {
                }

                y = blockPos.above().getY();
            }
        } else {
            while(true) {
                if (!this.mob.canStandOnFluid(blockState.getFluidState())) {
                    --y;
                    break;
                }

                ++y;
                blockState = this.currentContext.getBlockState(mutableBlockPos.set(this.mob.getX(), y, this.mob.getZ()));
            }
        }

        // Mowzie's Mobs: "account for node size"
        float radius = this.mob.getBbWidth() * 0.5F;
        int x = Mth.floor(this.mob.getX() - radius);
        int z = Mth.floor(this.mob.getZ() - radius);
        if (!this.canStartAt(mutableBlockPos.set(x, y, z))) {
            if (this.canStartAt(mutableBlockPos.set(boundingBox.minX - radius, y, boundingBox.minZ - radius))
                    || this.canStartAt(mutableBlockPos.set(boundingBox.minX - radius, y, boundingBox.maxZ - radius))
                    || this.canStartAt(mutableBlockPos.set(boundingBox.maxX - radius, y, boundingBox.minZ - radius))
                    || this.canStartAt(mutableBlockPos.set(boundingBox.maxX - radius, y, boundingBox.maxZ - radius))) {
                return this.getStartNode(mutableBlockPos);
            }
        }

        return this.getStartNode(BlockPos.containing(x, y, z));
        // End Mowzie's Mobs patch
    }

    @Nullable
    protected Node findAcceptedNode(int pX, int pY, int pZ, int pStep, double pFloor, Direction pDirection, PathType pPathType) {
        Node result = null;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        double floorLevel = this.getFloorLevel(mutableBlockPos.set(pX, pY, pZ));
        if (floorLevel - pFloor > ((WalkNodeEvaluatorAccess)this).callGetMobJumpHeight()) {
            return null;
        } else {
            PathType cachedBlockType = this.getCachedPathType(pX, pY, pZ);
            float pathfindingMalus = this.mob.getPathfindingMalus(cachedBlockType);
            double radius = (double)this.mob.getBbWidth() / 2.0D;
            if (pathfindingMalus >= 0.0F) {
                result = ((WalkNodeEvaluatorAccess)this).callGetNodeAndUpdateCostToMax(pX, pY, pZ, cachedBlockType, pathfindingMalus);
            }

            if (WalkNodeEvaluatorAccess.callDoesBlockHavePartialCollision(pPathType) && result != null && result.costMalus >= 0.0F && !((WalkNodeEvaluatorAccess)this).callCanReachWithoutCollision(result)) {
                result = null;
            }

            if (cachedBlockType != PathType.WALKABLE && (!this.isAmphibious() || cachedBlockType != PathType.WATER)) {
                if ((result == null || result.costMalus < 0.0F) && pStep > 0 && (cachedBlockType != PathType.FENCE || this.canWalkOverFences()) && cachedBlockType != PathType.UNPASSABLE_RAIL && cachedBlockType != PathType.TRAPDOOR && cachedBlockType != PathType.POWDER_SNOW) {
                    result = this.findAcceptedNode(pX, pY + 1, pZ, pStep - 1, pFloor, pDirection, pPathType);
                    if (result != null && (result.type == PathType.OPEN || result.type == PathType.WALKABLE) && this.mob.getBbWidth() < 1.0F) {
                        double d2 = (double)(pX - pDirection.getStepX()) + 0.5D;
                        double d3 = (double)(pZ - pDirection.getStepZ()) + 0.5D;
                        AABB aabb = new AABB(
                                d2 - radius,
                                this.getFloorLevel(mutableBlockPos.set(d2, pY + 1, d3)) + 0.001D,
                                d3 - radius,
                                d2 + radius,
                                (double)this.mob.getBbHeight() + this.getFloorLevel(mutableBlockPos.set(result.x, result.y, (double)result.z)) - 0.002D,
                                d3 + radius);
                        if (((WalkNodeEvaluatorAccess)this).callHasCollisions(aabb)) {
                            result = null;
                        }
                    }
                }

                if (!this.isAmphibious() && cachedBlockType == PathType.WATER && !this.canFloat()) {
                    if (this.getCachedPathType(pX, pY - 1, pZ) != PathType.WATER) {
                        return result;
                    }

                    while(pY > this.mob.level().getMinBuildHeight()) {
                        --pY;
                        cachedBlockType = this.getCachedPathType(pX, pY, pZ);
                        if (cachedBlockType != PathType.WATER) {
                            return result;
                        }

                        result = ((WalkNodeEvaluatorAccess)this).callGetNodeAndUpdateCostToMax(pX, pY, pZ, cachedBlockType, this.mob.getPathfindingMalus(cachedBlockType));
                    }
                }

                if (cachedBlockType == PathType.OPEN) {
                    // Mowzie's Mobs: "account for node size"
                    AABB collision = new AABB(
                            pX - radius + this.entityWidth * 0.5D, pY + 0.001D, pZ - radius + this.entityDepth * 0.5D,
                            pX + radius + this.entityWidth * 0.5D, pY + this.mob.getBbHeight(), pZ + radius + this.entityDepth * 0.5D
                    );
                    if (((WalkNodeEvaluatorAccess)this).callHasCollisions(collision)) {
                        return null;
                    }
                    if (this.mob.getBbWidth() >= 1.0F) {
                        PathType down = this.getCachedPathType(pX, pY - 1, pZ);
                        if (down == PathType.BLOCKED) {
                            result = this.getNode(pX, pY, pZ);
                            result.type = PathType.WALKABLE;
                            result.costMalus = Math.max(result.costMalus, pathfindingMalus);
                            return result;
                        }
                    }
                    // End Mowzie's Mobs patch


                    int fallDistance = 0;
                    int i = pY;

                    while(cachedBlockType == PathType.OPEN) {
                        --pY;
                        if (pY < this.mob.level().getMinBuildHeight()) {
                            return ((WalkNodeEvaluatorAccess)this).callGetBlockedNode(pX, i, pZ);
                        }

                        if (fallDistance++ >= this.mob.getMaxFallDistance()) {
                            return ((WalkNodeEvaluatorAccess)this).callGetBlockedNode(pX, pY, pZ);
                        }

                        cachedBlockType = this.getCachedPathType(pX, pY, pZ);
                        pathfindingMalus = this.mob.getPathfindingMalus(cachedBlockType);
                        if (cachedBlockType != PathType.OPEN && pathfindingMalus >= 0.0F) {
                            result = ((WalkNodeEvaluatorAccess)this).callGetNodeAndUpdateCostToMax(pX, pY, pZ, cachedBlockType, pathfindingMalus);
                            break;
                        }

                        if (pathfindingMalus < 0.0F) {
                            return ((WalkNodeEvaluatorAccess)this).callGetBlockedNode(pX, pY, pZ);
                        }
                    }
                }

                if (WalkNodeEvaluatorAccess.callDoesBlockHavePartialCollision(cachedBlockType) && result == null) {
                    result = this.getNode(pX, pY, pZ);
                    result.closed = true;
                    result.type = cachedBlockType;
                    result.costMalus = cachedBlockType.getMalus();
                }

                return result;
            } else {
                return result;
            }
        }
    }

    public PathType getBlockPathTypeWithCustomEntitySize(PathfindingContext context, int pX, int pY, int pZ, Mob pMob, int entityWidth, int entityHeight, int entityDepth) {
        EnumSet<PathType> blockPathTypes = EnumSet.noneOf(PathType.class);
        PathType blockPathType = PathType.BLOCKED;
        blockPathType = this.getBlockPathTypesWithCustomEntitySize(context, pX, pY, pZ, blockPathTypes, blockPathType, pMob.blockPosition(), entityWidth, entityHeight, entityDepth);
        if (blockPathTypes.contains(PathType.FENCE)) {
            return PathType.FENCE;
        } else if (blockPathTypes.contains(PathType.UNPASSABLE_RAIL)) {
            return PathType.UNPASSABLE_RAIL;
        } else {
            PathType blockpathtypes1 = PathType.BLOCKED;

            for(PathType blockpathtypes2 : blockPathTypes) {
                if (pMob.getPathfindingMalus(blockpathtypes2) < 0.0F) {
                    return blockpathtypes2;
                }

                if (pMob.getPathfindingMalus(blockpathtypes2) >= pMob.getPathfindingMalus(blockpathtypes1)) {
                    blockpathtypes1 = blockpathtypes2;
                }
            }

            return blockPathType == PathType.OPEN && pMob.getPathfindingMalus(blockpathtypes1) == 0.0F && this.entityWidth <= 1 ? PathType.OPEN : blockpathtypes1;
        }
    }

    private PathType getBlockPathTypesWithCustomEntitySize(PathfindingContext context, int pXOffset, int pYOffset, int pZOffset, EnumSet<PathType> pOutput, PathType resultType, BlockPos pPos, int entityWidth, int entityHeight, int entityDepth) {
        for(int xStep = 0; xStep < entityWidth; ++xStep) {
            for(int yStep = 0; yStep < entityHeight; ++yStep) {
                for(int zStep = 0; zStep < entityDepth; ++zStep) {
                    int x = xStep + pXOffset;
                    int y = yStep + pYOffset;
                    int z = zStep + pZOffset;
                    PathType currentType = this.getPathType(context, x, y, z);
                    currentType = this.evaluatePathType(context, pPos, currentType);
                    if (xStep == 0 && yStep == 0 && zStep == 0) {
                        resultType = currentType;
                    }

                    pOutput.add(currentType);
                }
            }
        }

        return resultType;
    }

    // WalkNodeEvaluator#evaluateBlockPathType before 1.20.5; vanilla now does this inside getPathTypeWithinMobBB
    private PathType evaluatePathType(PathfindingContext context, BlockPos mobPos, PathType pathType) {
        boolean canPassDoors = this.canPassDoors();
        if (pathType == PathType.DOOR_WOOD_CLOSED && this.canOpenDoors() && canPassDoors) {
            pathType = PathType.WALKABLE_DOOR;
        }

        if (pathType == PathType.DOOR_OPEN && !canPassDoors) {
            pathType = PathType.BLOCKED;
        }

        if (pathType == PathType.RAIL
                && this.getPathType(context, mobPos.getX(), mobPos.getY(), mobPos.getZ()) != PathType.RAIL
                && this.getPathType(context, mobPos.getX(), mobPos.getY() - 1, mobPos.getZ()) != PathType.RAIL) {
            pathType = PathType.UNPASSABLE_RAIL;
        }

        return pathType;
    }
}
