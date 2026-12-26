package com.gregtechceu.gtceu.common.machine.kinetic;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.gui.widget.IntInput;
import com.gregtechceu.gtceu.api.machine.ConditionalSubscriptionHandler;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.TieredEnergyMachine;
import com.gregtechceu.gtceu.api.machine.feature.IFancyUIMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableEnergyContainer;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.syncdata.ISubscription;
import com.lowdragmc.lowdraglib2.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib2.syncdata.annotation.Persisted;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import dev.vfyjxf.taffy.style.AlignContent;
import dev.vfyjxf.taffy.style.AlignItems;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ElectricGearBoxMachine extends TieredEnergyMachine implements IKineticMachine, IFancyUIMachine {

    @Getter
    public final int maxAmps;
    @Getter
    @Persisted
    @DescSynced
    protected int currentAmps;
    protected final ConditionalSubscriptionHandler rotationSubscription;
    @Nullable
    protected ISubscription energySubs;

    public ElectricGearBoxMachine(IMachineBlockEntity holder, int tier, int maxAmps) {
        super(holder, tier, maxAmps);
        this.maxAmps = maxAmps;
        this.currentAmps = maxAmps;
        this.rotationSubscription = new ConditionalSubscriptionHandler(this, this::outputRotation,
                this::shouldOutputRotation);
    }

    //////////////////////////////////////
    // ***** Initialization *****//
    //////////////////////////////////////

    @Override
    protected NotifiableEnergyContainer createEnergyContainer(Object... args) {
        var tierVoltage = GTValues.V[tier];
        var amps = (int) args[0];
        NotifiableEnergyContainer container;
        if (isEnergyEmitter()) {
            container = NotifiableEnergyContainer.emitterContainer(this, tierVoltage * 64L, tierVoltage, amps);
            container.setSideOutputCondition(dir -> dir.getAxis() != getRotationFacing().getAxis());
        } else {
            container = NotifiableEnergyContainer.receiverContainer(this, tierVoltage * 64L, tierVoltage, amps);
            container.setSideInputCondition(dir -> dir.getAxis() != getRotationFacing().getAxis());
        }
        return container;
    }

    @Override
    protected boolean isEnergyEmitter() {
        return !getKineticDefinition().isSource();
    }

    public void setCurrentAmps(int currentAmps) {
        this.currentAmps = Mth.clamp(currentAmps, 0, maxAmps);
        if (this.currentAmps == 0) {
            getKineticHolder().stopWorking();
        }
        rotationSubscription.updateSubscription();
    }

    public float getCurrentRPM() {
        return this.getCurrentAmps() * 8;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!isRemote()) {
            energySubs = energyContainer.addChangedListener(rotationSubscription::updateSubscription);
            rotationSubscription.initialize(getLevel());
        }
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (energySubs != null) {
            energySubs.unsubscribe();
            energySubs = null;
        }
        rotationSubscription.unsubscribe();
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        if (!isRemote()) {
            if (oldFacing.getAxis() != newFacing.getAxis()) {
                var holder = getKineticHolder();
                if (holder.hasNetwork()) {
                    holder.getOrCreateNetwork().remove(holder);
                }
                holder.detachKinetics();
                holder.removeSource();
            }
        }
    }

    //////////////////////////////////////
    // ***** Rotation Logic *****//
    //////////////////////////////////////

    protected boolean shouldOutputRotation() {
        return this.getKineticDefinition().isSource() && this.getCurrentAmps() > 0 &&
                this.energyContainer.getEnergyStored() > 0;
    }

    protected void outputRotation() {
        if (this.getKineticDefinition().isSource()) {
            if (getCurrentAmps() == 0) {
                this.getKineticHolder().stopWorking();
            } else {
                var maxCharged = this.getCurrentAmps() * this.energyContainer.getInputVoltage();
                var charged = this.energyContainer.removeEnergy(maxCharged);
                if (charged > 0) {
                    this.getKineticHolder().scheduleWorking(
                            this.getCurrentRPM() * this.getKineticDefinition().getTorque() * charged / maxCharged,
                            false, 10);
                } else {
                    this.getKineticHolder().stopWorking();
                }
            }
        }
        this.rotationSubscription.updateSubscription();
    }

    @Override
    public UIElement createUIWidget() {
        var group = new UIElement();
        group.layout(layout -> layout.justifyContent(AlignContent.CENTER).alignItems(AlignItems.CENTER).gapAll(4)
                .paddingAll(4));

        var speedLabel = new Label();
        speedLabel.getTextStyle().adaptiveWidth(true).textAlignHorizontal(Horizontal.CENTER);
        speedLabel.bind(DataBindingBuilder
                .componentS2C(() -> Component.literal("Speed: " + getKineticHolder().getWorkingSpeed())).build());

        var ampsInput = new IntInput(this::getCurrentAmps, this::setCurrentAmps);
        ampsInput.setMin(0);
        ampsInput.setMax(maxAmps);

        var rpmLabel = new Label();
        rpmLabel.getTextStyle().adaptiveWidth(true).textAlignHorizontal(Horizontal.CENTER);
        rpmLabel.bind(DataBindingBuilder.componentS2C(() -> Component.literal(getCurrentRPM() + "rpm")).build());

        group.addChildren(speedLabel, ampsInput, rpmLabel);
        return group;
    }

    @Override
    public boolean hasPlayerInventory() {
        return false;
    }
}
