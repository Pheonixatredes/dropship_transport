package com.darkp.dropshiptransport.block;

import com.darkp.dropshiptransport.block.entity.LaunchTerminalBlockEntity;
import com.darkp.dropshiptransport.registry.DTBlockEntities;
import com.darkp.dropshiptransport.registry.DTTags;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class LaunchTerminalBlock extends BaseEntityBlock {
    public static final MapCodec<LaunchTerminalBlock> CODEC = simpleCodec(LaunchTerminalBlock::new);
    public static final int PAD_SIZE = 23;
    public static final int PAD_RADIUS = 11;
    public static final int CLEARANCE_HEIGHT = 16;
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final ResourceLocation AVP_REDSTONE_GENERATOR = ResourceLocation.fromNamespaceAndPath("avp_human", "redstone_generator");
    private static final VoxelShape SHAPE = Shapes.box(0.0625, 0.0, 0.0625, 0.9375, 2.0, 0.9375);

    public LaunchTerminalBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LaunchTerminalBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (blockEntityType == DTBlockEntities.LAUNCH_TERMINAL.get()) {
            return (tickerLevel, tickerPos, tickerState, blockEntity) -> LaunchTerminalBlockEntity.tick(
                    tickerLevel,
                    tickerPos,
                    tickerState,
                    (LaunchTerminalBlockEntity) blockEntity
            );
        }
        return null;
    }

    @Override
    protected VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            // This is a temporary client-side test screen.
            // The server still validates the pad/state and sends chat feedback,
            // but the client must actually open the Screen locally.
            com.darkp.dropshiptransport.client.ClientHooks.openLaunchTerminalScreen(pos);
            return InteractionResult.SUCCESS;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof LaunchTerminalBlockEntity terminal)) {
            return InteractionResult.CONSUME;
        }

        terminal.refreshMultiblockNow(level, pos);
        ValidationReport report = diagnosePad(level, pos);

        if (!terminal.isMultiblockValid()) {
            player.displayClientMessage(Component.literal("Landing pad incomplete: requires a 23 x 23 AVP_Human pad with a redstone generator under the terminal.").withStyle(ChatFormatting.RED), false);
            player.displayClientMessage(Component.literal(report.message()).withStyle(ChatFormatting.GRAY), false);
            player.displayClientMessage(Component.literal("Generator: " + pos.below().toShortString() + " | " + registryName(level.getBlockState(pos.below()))).withStyle(ChatFormatting.DARK_AQUA), false);
            return InteractionResult.CONSUME;
        }

        if (terminal.getPadCenter() != null) {
            player.displayClientMessage(Component.literal("Landing pad detected. Center: " + terminal.getPadCenter().toShortString() + " State: " + terminal.getState().name()).withStyle(ChatFormatting.GREEN), true);
        }

        if (terminal.isWorkingLockedFor(player)) {
            player.displayClientMessage(Component.literal("Launch terminal is currently in use.").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.CONSUME;
        }

        if (!terminal.canOpen(player)) {
            player.displayClientMessage(Component.literal("Launch terminal is not ready yet. State: " + terminal.getState().name()).withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.CONSUME;
        }

        player.displayClientMessage(Component.literal("Opening launch terminal menu.").withStyle(ChatFormatting.GREEN), true);
        return InteractionResult.CONSUME;
    }

    public static Optional<MultiblockResult> findValidPad(Level level, BlockPos terminalPos) {
        BlockPos generatorPos = terminalPos.below();
        if (!isAvpRedstoneGenerator(level.getBlockState(generatorPos))) {
            return Optional.empty();
        }

        for (Direction inward : Direction.Plane.HORIZONTAL) {
            // Case 1: generator replaces the center block of the outer steel frame.
            BlockPos centerFromFrameGenerator = generatorPos.relative(inward, PAD_RADIUS);
            if (validatePadAt(level, centerFromFrameGenerator, generatorPos, true).valid()) {
                return Optional.of(new MultiblockResult(centerFromFrameGenerator, inward));
            }

            // Case 2: generator sits one block outside the frame, with steel frame directly behind it.
            BlockPos centerFromOutsideGenerator = generatorPos.relative(inward, PAD_RADIUS + 1);
            if (validatePadAt(level, centerFromOutsideGenerator, generatorPos, false).valid()) {
                return Optional.of(new MultiblockResult(centerFromOutsideGenerator, inward));
            }
        }

        return Optional.empty();
    }

    public static ValidationReport diagnosePad(Level level, BlockPos terminalPos) {
        BlockPos generatorPos = terminalPos.below();
        if (!isAvpRedstoneGenerator(level.getBlockState(generatorPos))) {
            return new ValidationReport(false, "Block under terminal is not avp_human:redstone_generator. Found " + registryName(level.getBlockState(generatorPos)) + " at " + generatorPos.toShortString());
        }

        ValidationReport best = new ValidationReport(false, "No 23 x 23 pad candidate checked yet.");
        for (Direction inward : Direction.Plane.HORIZONTAL) {
            BlockPos centerA = generatorPos.relative(inward, PAD_RADIUS);
            ValidationReport a = validatePadAt(level, centerA, generatorPos, true);
            if (a.valid()) {
                return new ValidationReport(true, "Pad valid. Generator is on frame. Inward: " + inward.getName() + " center: " + centerA.toShortString());
            }
            best = a;

            BlockPos centerB = generatorPos.relative(inward, PAD_RADIUS + 1);
            ValidationReport b = validatePadAt(level, centerB, generatorPos, false);
            if (b.valid()) {
                return new ValidationReport(true, "Pad valid. Generator is outside frame. Inward: " + inward.getName() + " center: " + centerB.toShortString());
            }
            best = b;
        }
        return best;
    }

    private static ValidationReport validatePadAt(Level level, BlockPos center, BlockPos generatorPos, boolean generatorMayReplaceFrame) {
        int minX = center.getX() - PAD_RADIUS;
        int maxX = center.getX() + PAD_RADIUS;
        int minZ = center.getZ() - PAD_RADIUS;
        int maxZ = center.getZ() + PAD_RADIUS;
        int y = center.getY();

        boolean generatorInsideBounds = generatorPos.getY() == y
                && generatorPos.getX() >= minX && generatorPos.getX() <= maxX
                && generatorPos.getZ() >= minZ && generatorPos.getZ() <= maxZ;

        if (generatorInsideBounds && !generatorMayReplaceFrame) {
            return new ValidationReport(false, "Candidate failed: generator is inside pad but this candidate expected it outside. Center " + center.toShortString());
        }

        if (!generatorInsideBounds && generatorMayReplaceFrame) {
            return new ValidationReport(false, "Candidate failed: generator is outside pad but this candidate expected it on the frame. Center " + center.toShortString());
        }

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                BlockPos checkPos = new BlockPos(x, y, z);
                BlockState checkState = level.getBlockState(checkPos);
                boolean isFrame = x == minX || x == maxX || z == minZ || z == maxZ;

                if (checkPos.equals(generatorPos)) {
                    if (!isFrame) {
                        return new ValidationReport(false, "Generator must be centered on a side frame block, not inside the concrete area. Position " + checkPos.toShortString());
                    }
                    if (!isAvpRedstoneGenerator(checkState)) {
                        return new ValidationReport(false, "Expected redstone generator at " + checkPos.toShortString() + " but found " + registryName(checkState));
                    }
                    continue;
                }

                if (isFrame) {
                    if (!isLandingPadFrame(checkState)) {
                        return new ValidationReport(false, "Frame mismatch at " + checkPos.toShortString() + ": expected chiseled_steel or steel_column, found " + registryName(checkState) + ". Candidate center " + center.toShortString());
                    }
                } else if (!isLandingPadConcrete(checkState)) {
                    return new ValidationReport(false, "Center mismatch at " + checkPos.toShortString() + ": expected any industrial_concrete color, found " + registryName(checkState) + ". Candidate center " + center.toShortString());
                }
            }
        }

        return new ValidationReport(true, "Pad valid at center " + center.toShortString());
    }

    private static boolean isLandingPadFrame(BlockState state) {
        if (state.is(DTTags.LANDING_PAD_FRAME)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return key.getNamespace().equals("avp_human") && (key.getPath().equals("chiseled_steel") || key.getPath().equals("steel_column"));
    }

    private static boolean isLandingPadConcrete(BlockState state) {
        if (state.is(DTTags.LANDING_PAD_CONCRETE)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return key.getNamespace().equals("avp_human") && (key.getPath().equals("industrial_concrete") || key.getPath().endsWith("_industrial_concrete"));
    }

    private static boolean isAvpRedstoneGenerator(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(AVP_REDSTONE_GENERATOR);
    }

    private static String registryName(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }

    public record MultiblockResult(BlockPos center, Direction inwardDirection) {}
    public record ValidationReport(boolean valid, String message) {}
}
