package com.gregtechceu.gtceu.common.blockentity;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntityHelper;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.client.model.machine.MachineRenderState;
import com.gregtechceu.gtceu.common.machine.kinetic.IKineticMachine;
import com.gregtechceu.gtceu.common.machine.kinetic.KineticMachineDefinition;
import com.gregtechceu.gtceu.common.machine.trait.NotifiableStressTrait;
import com.gregtechceu.gtceu.common.registry.GTRegistration;
import com.gregtechceu.gtceu.syncdata.LegacyManagedData;

import com.lowdragmc.lowdraglib2.Platform;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.syncdata.storage.FieldManagedStorage;
import com.lowdragmc.lowdraglib2.syncdata.storage.MultiManagedStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticEffectHandler;
import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import com.simibubi.create.content.kinetics.transmission.SplitShaftVisual;
import com.simibubi.create.foundation.utility.CreateLang;
import com.tterrag.registrate.util.OneTimeEventReceiver;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

public class KineticMachineBlockEntity extends SplitShaftBlockEntity implements IMachineBlockEntity {

    @Getter
    private final FieldManagedStorage syncStorage = new FieldManagedStorage(this);
    private final MetaMachineBlockEntityHelper helper;
    @Getter
    public float workingSpeed;
    public boolean reActivateSource;
    private int ticksUntilStop = -1;

    protected KineticMachineBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
        this.helper = new MetaMachineBlockEntityHelper(this);
        this.helper.init();
    }

    public static KineticMachineBlockEntity create(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        return new KineticMachineBlockEntity(typeIn, pos, state);
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    public static void onBlockEntityRegister(BlockEntityType blockEntityType) {
        if (GTCEu.isClientSide()) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> OneTimeEventReceiver.addModListener(GTRegistration.REGISTRATE,
                            FMLClientSetupEvent.class,
                            ($) -> SimpleBlockEntityVisualizer
                                    .builder((BlockEntityType<KineticMachineBlockEntity>) blockEntityType)
                                    .factory(SplitShaftVisual::new)
                                    .neverSkipVanillaRender()
                                    .apply()));
        }
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        var result = helper.getCapability(cap, side);
        return result.isPresent() ? result : super.getCapability(cap, side);
    }

    @Override
    public KineticMachineDefinition getDefinition() {
        return (KineticMachineDefinition) IMachineBlockEntity.super.getDefinition();
    }

    @Override
    public KineticMachineBlockEntity self() {
        return this;
    }

    @Override
    public MultiManagedStorage getRootStorage() {
        return helper.getRootStorage();
    }

    @Override
    public MetaMachine getMetaMachine() {
        return helper.getMetaMachine();
    }

    @Override
    public MachineRenderState getRenderState() {
        return helper.getRenderState();
    }

    @Override
    public void setRenderState(MachineRenderState state) {
        helper.setRenderState(state);
    }

    @Override
    public long getOffset() {
        return helper.getOffset();
    }

    @Override
    public boolean triggerEvent(int id, int para) {
        return helper.triggerEvent(id, para) || super.triggerEvent(id, para);
    }

    // SmartBlockEntity#setRemoved is final; invalidate() runs on both block removal and chunk unload
    @Override
    public void invalidate() {
        super.invalidate();
        helper.setRemoved();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        helper.onLoad();
    }

    @Override
    public void setChanged() {
        helper.setChanged();
    }

    @Override
    public boolean shouldRenderGrid(Player player, BlockPos pos, BlockState state, ItemStack held,
                                    Set<GTToolType> toolTypes) {
        return helper.shouldRenderGrid(player, pos, state, held, toolTypes);
    }

    @Override
    public @Nullable SpriteTexture sideTips(Player player, BlockPos pos, BlockState state, Set<GTToolType> toolTypes,
                                            Direction side) {
        return helper.sideTips(player, pos, state, toolTypes, side);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public AABB getRenderBoundingBox() {
        return helper.getRenderBoundingBox();
    }

    //////////////////////////////////////
    // ********* Create *********//
    //////////////////////////////////////

    public KineticEffectHandler getEffects() {
        return effects;
    }

    @Override
    public Direction getSourceFacing() {
        if (source == null) {
            return getMetaMachine() instanceof IKineticMachine kineticMachine ?
                    kineticMachine.getRotationFacing() : Direction.NORTH;
        }
        return super.getSourceFacing();
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        if (getMetaMachine() instanceof IKineticMachine kineticMachine) {
            return kineticMachine.getRotationSpeedModifier(face);
        }
        return 1;
    }

    @Override
    public float getGeneratedSpeed() {
        return getDefinition().isSource() ? workingSpeed : 0;
    }

    public float scheduleWorking(float su, boolean simulate) {
        if (getDefinition().isSource()) {
            float speed = Math.min(256f, su / getDefinition().getTorque());
            if (!simulate) {
                ticksUntilStop = -1;
                if (workingSpeed != speed) {
                    workingSpeed = speed;
                    updateGeneratedRotation();
                }
            }
            return speed * getDefinition().getTorque();
        }
        return 0;
    }

    public float scheduleWorking(float su, boolean simulate, int stopDelayTicks) {
        float result = scheduleWorking(su, simulate);
        if (!simulate && getDefinition().isSource() && workingSpeed != 0) {
            ticksUntilStop = stopDelayTicks;
        }
        return result;
    }

    public void stopWorking() {
        ticksUntilStop = -1;
        if (getDefinition().isSource() && getGeneratedSpeed() != 0) {
            workingSpeed = 0;
            updateGeneratedRotation();
        }
    }

    @Override
    public void setSpeed(float speed) {
        float prevSpeed = this.speed;
        super.setSpeed(speed);
        if (prevSpeed != speed && this.level != null && !this.level.isClientSide) {
            var traits = getMetaMachine().getTraits();
            for (int i = 0; i < traits.size(); i++) {
                if (traits.get(i) instanceof NotifiableStressTrait stressTrait) {
                    stressTrait.notifyListeners();
                }
            }
        }
    }

    @Override
    public void removeSource() {
        if (getDefinition().isSource() && this.hasSource() && this.isSource()) {
            this.reActivateSource = true;
        }
        super.removeSource();
    }

    @Override
    public void setSource(BlockPos source) {
        super.setSource(source);
        if (!getDefinition().isSource() || this.level == null) return;
        BlockEntity tileEntity = this.level.getBlockEntity(source);
        if (tileEntity instanceof KineticBlockEntity sourceTe) {
            if (this.reActivateSource && Math.abs(sourceTe.getSpeed()) >= Math.abs(this.getGeneratedSpeed())) {
                this.reActivateSource = false;
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (getDefinition().isSource()) {
            if (this.reActivateSource) {
                this.updateGeneratedRotation();
                this.reActivateSource = false;
            }
            if (this.level != null && !this.level.isClientSide && ticksUntilStop > 0) {
                if (--ticksUntilStop == 0) {
                    ticksUntilStop = -1;
                    stopWorking();
                }
            }
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!IRotate.StressImpact.isEnabled()) {
            return added;
        }
        float stressBase = this.calculateAddedStressCapacity();
        if (!Mth.equal(stressBase, 0)) {
            CreateLang.translate("gui.goggles.generator_stats").forGoggles(tooltip);
            CreateLang.translate("tooltip.capacityProvided").style(ChatFormatting.GRAY).forGoggles(tooltip);
            float speed = this.getTheoreticalSpeed();
            if (speed != this.getGeneratedSpeed() && speed != 0.0F) {
                stressBase *= this.getGeneratedSpeed() / speed;
            }

            speed = Math.abs(speed);
            float stressTotal = stressBase * speed;
            CreateLang.number(stressTotal).translate("generic.unit.stress").style(ChatFormatting.AQUA).space()
                    .add(CreateLang.translate("gui.goggles.at_current_speed").style(ChatFormatting.DARK_GRAY))
                    .forGoggles(tooltip, 1);
            added = true;
        }

        return added;
    }

    public void updateGeneratedRotation() {
        if (!getDefinition().isSource() || this.level == null) return;
        float speed = this.getGeneratedSpeed();
        float prevSpeed = this.speed;
        if (!this.level.isClientSide) {
            if (prevSpeed != speed) {
                if (!this.hasSource()) {
                    IRotate.SpeedLevel levelBefore = IRotate.SpeedLevel.of(this.speed);
                    IRotate.SpeedLevel levelafter = IRotate.SpeedLevel.of(speed);
                    if (levelBefore != levelafter) {
                        this.effects.queueRotationIndicators();
                    }
                }

                this.applyNewSpeed(prevSpeed, speed);
            }

            if (this.hasNetwork() && speed != 0.0F) {
                KineticNetwork network = this.getOrCreateNetwork();
                this.getOrCreateNetwork().updateCapacityFor(this, this.calculateAddedStressCapacity());
                this.getOrCreateNetwork().updateStressFor(this, this.calculateStressApplied());
                network.updateStress();
            }

            this.onSpeedChanged(prevSpeed);
            this.sendData();
        }
    }

    public void applyNewSpeed(float prevSpeed, float speed) {
        if (speed == 0.0F) {
            if (this.hasSource()) {
                this.getOrCreateNetwork().updateCapacityFor(this, 0.0F);
                this.getOrCreateNetwork().updateStressFor(this, this.calculateStressApplied());
            } else {
                this.detachKinetics();
                this.setSpeed(0.0F);
                this.setNetwork(null);
            }
        } else if (prevSpeed == 0.0F) {
            this.setSpeed(speed);
            this.setNetwork(this.worldPosition.asLong());
            this.attachKinetics();
        } else if (this.hasSource()) {
            if (Math.abs(prevSpeed) >= Math.abs(speed)) {
                if (Math.signum(prevSpeed) != Math.signum(speed) && this.level != null) {
                    this.level.destroyBlock(this.worldPosition, true);
                }
            } else {
                this.detachKinetics();
                this.setSpeed(speed);
                this.source = null;
                this.setNetwork(this.worldPosition.asLong());
                this.attachKinetics();
            }
        } else {
            this.detachKinetics();
            this.setSpeed(speed);
            this.attachKinetics();
        }
    }

    @Override
    protected void write(CompoundTag compound, boolean clientPacket) {
        super.write(compound, clientPacket);
        compound.putFloat("workingSpeed", workingSpeed);
        if (clientPacket) {
            compound.remove(LegacyManagedData.MANAGED);
            compound.put(getSyncTag(), serializeInitialData(Platform.getFrozenRegistry()));
        }
    }

    @Override
    public void writeSafe(CompoundTag compound) {
        super.writeSafe(compound);
        compound.remove(LegacyManagedData.MANAGED);
    }

    @Override
    protected void read(CompoundTag compound, boolean clientPacket) {
        if (!clientPacket) {
            helper.load(compound);
        }
        super.read(compound, clientPacket);
        workingSpeed = (compound.contains("workingSpeed")) ? compound.getFloat("workingSpeed") : 0;
        if (!clientPacket && workingSpeed != 0) {
            ticksUntilStop = 20;
        }
    }
}
