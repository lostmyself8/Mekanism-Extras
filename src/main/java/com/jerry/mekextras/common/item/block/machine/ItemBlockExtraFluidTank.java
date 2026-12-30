package com.jerry.mekextras.common.item.block.machine;

import com.jerry.mekextras.common.block.attribute.ExtraAttribute;
import com.jerry.mekextras.common.block.basic.BlockExtraFluidTank;
import com.jerry.mekextras.common.registries.ExtraDataComponents;
import com.jerry.mekextras.common.tier.ExtraFluidTankTier;

import mekanism.api.MekanismDispenseBehaviorIds;
import mekanism.api.security.IItemSecurityUtils;
import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.capabilities.proxy.AutomatedResourceHandler;
import mekanism.common.item.block.MekanismBlockItem;
import mekanism.common.item.interfaces.IModeItem.IAttachmentBasedModeItem;
import mekanism.common.lib.security.ItemSecurityUtils;
import mekanism.common.lib.transaction.TransactionHelper;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.tile.interfaces.IFluidContainerManager.ContainerEditMode;
import mekanism.common.util.ItemAccessUtils;
import mekanism.common.util.text.BooleanStateDisplay.OnOff;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidInstance;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import org.jspecify.annotations.Nullable;

public class ItemBlockExtraFluidTank extends MekanismBlockItem implements IAttachmentBasedModeItem<Boolean> {

    public ItemBlockExtraFluidTank(BlockExtraFluidTank block, Properties properties) {
        super(block, properties
                .component(ExtraDataComponents.FLUID_TANK_TIER, ExtraAttribute.getAdvancedTierNN(block, ExtraFluidTankTier.class))
                .component(MekanismDataComponents.BUCKET_MODE, false)
                .component(MekanismDataComponents.EDIT_MODE, ContainerEditMode.BOTH)
                .dispensed(MekanismDispenseBehaviorIds.FLUID_TANK));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
        if (getMode(stack) && !entity.isBaby()) {
            Level level = player.level();
            // Protect against any mods that might be doing transactional logic, such as if an auto clicker validates it
            // has enough energy before calling this method
            try (Transaction transaction = TransactionHelper.openTransactionSafe()) {
                ItemAccess itemAccess = ItemAccess.forStack(stack);
                if (ItemSecurityUtils.get().tryClaimItem(level, player, itemAccess, transaction)) {
                    transaction.commit();
                    return InteractionResult.SUCCESS.heldItemTransformedTo(ItemAccessUtils.asStack(itemAccess));
                } else if (!IItemSecurityUtils.INSTANCE.canAccessOrDisplayError(player, itemAccess)) {
                    return InteractionResult.FAIL;
                }
                SoundEvent milkSound = getMilkSound(entity);
                if (milkSound != null) {
                    // Update the item access to take whether the player is in creative into account, and to allow it to
                    // put any overflow into other slots in the player's inventory
                    itemAccess = ItemAccess.forPlayerInteraction(player, hand);
                    ResourceHandler<FluidResource> fluidHandler = getOneByOneFluidHandler(itemAccess);
                    // If there isn't a fluid handler then there is something wrong with the stack, treat it as a normal
                    // stack and skip
                    if (fluidHandler != null) {
                        // Try to insert the fluid
                        if (fluidHandler.insert(FluidResource.of(NeoForgeMod.MILK), FluidInstance.BUCKET_VOLUME, transaction) == 0) {
                            // Fail if we can't insert any, we allow partial bucket amounts for milking though
                            return InteractionResult.FAIL;
                        }
                        player.playSound(milkSound, 1.0F, 1.0F);
                        transaction.commit();
                        return InteractionResult.SUCCESS.heldItemTransformedTo(ItemAccessUtils.asStack(itemAccess));
                    }
                }
            }
        }
        return InteractionResult.PASS;
    }

    @Nullable
    private SoundEvent getMilkSound(LivingEntity entity) {
        return switch (entity) {
            case Goat goat -> goat.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_MILK : SoundEvents.GOAT_MILK;
            case MushroomCow _ -> SoundEvents.MOOSHROOM_MILK;
            case Cow _ -> SoundEvents.COW_MILK;
            default -> null;
        };
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        // Note: We don't need to check the stack size here, as we only want to allow placing it if it isn't in bucket
        // mode
        if (context.getPlayer() == null) {
            return InteractionResult.PASS;
        } else if (getMode(context.getItemInHand())) {
            return InteractionResult.PASS;
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemAccess itemAccess = ItemAccessUtils.playerHandAccess(player, hand);
        if (!getMode(itemAccess.getResource())) {
            return InteractionResult.PASS;
        }
        // Protect against any mods that might be doing transactional logic, such as if an auto clicker validates it has
        // enough energy before calling this method
        try (Transaction transaction = TransactionHelper.openTransactionSafe()) {
            if (ItemSecurityUtils.get().tryClaimItem(level, player, itemAccess, transaction)) {
                transaction.commit();
                return InteractionResult.SUCCESS.heldItemTransformedTo(ItemAccessUtils.asStack(itemAccess));
            } else if (!IItemSecurityUtils.INSTANCE.canAccessOrDisplayError(player, itemAccess)) {
                return InteractionResult.FAIL;
            }
            BlockHitResult result = getPlayerPOVHitResult(level, player, player.isShiftKeyDown() ? Fluid.NONE : Fluid.SOURCE_ONLY);
            // It can be null if there is nothing in range
            if (result.getType() != Type.BLOCK) {
                return InteractionResult.PASS;
            }
            BlockPos pos = result.getBlockPos();
            Direction direction = result.getDirection();
            BlockPos directionOffsetPos = pos.relative(direction);
            if (!level.mayInteract(player, pos) || !player.mayUseItemAt(directionOffsetPos, direction, ItemAccessUtils.asStack(itemAccess))) {
                // Check that mirrors BucketItem#use where it validates if the player may use the item at the given
                // position
                return InteractionResult.FAIL;
            }
            if (player.hasInfiniteMaterials()) {
                // Update the item access to take whether the player is in creative into account
                itemAccess = ItemAccess.forInfiniteMaterials(player, ItemAccessUtils.asStack(itemAccess));
            }
            ResourceHandler<FluidResource> fluidHandler = getOneByOneFluidHandler(itemAccess);
            if (fluidHandler == null) {
                // If something went wrong, and we don't have a fluid handler fail
                return InteractionResult.FAIL;
            } else if (player.isShiftKeyDown()) {
                // Note: Unlike buckets we try to be smarter and not actually perform the usage if nothing changed
                // because of the state already being fluid logged
                if (FluidUtil.tryPlaceFluid(fluidHandler, player, level, pos, true, transaction).isEmpty() &&
                        FluidUtil.tryPlaceFluid(fluidHandler, player, level, directionOffsetPos, true, transaction).isEmpty()) {
                    return InteractionResult.FAIL;
                }
            } else if (FluidUtil.tryPickupFluid(fluidHandler, player, level, pos, transaction).isEmpty()) {
                return InteractionResult.FAIL;
            }
            transaction.commit();
            return InteractionResult.SUCCESS.heldItemTransformedTo(ItemAccessUtils.asStack(itemAccess));
        }
    }

    @Nullable
    private static ResourceHandler<FluidResource> getOneByOneFluidHandler(ItemAccess itemAccess) {
        // Note: We wrap the fluid handler to force it interacting with the manual automation type so that it can bypass
        // the rate limit
        // and still work as a bucket when the tank's rate limit is less than a bucket
        return AutomatedResourceHandler.manual(Capabilities.FLUID.getCapability(itemAccess.oneByOne()));
    }

    @Override
    public DataComponentType<Boolean> getModeDataType() {
        return MekanismDataComponents.BUCKET_MODE.get();
    }

    @Override
    public Boolean getDefaultMode() {
        return Boolean.FALSE;
    }

    @Override
    public void changeMode(Player player, ItemAccess itemAccess, int shift, DisplayChange displayChange, TransactionContext transaction) {
        if (Math.abs(shift) % 2 == 1) {
            // We are changing by an odd amount, so toggle the mode
            boolean newState = !getMode(itemAccess);
            if (setMode(itemAccess, player, newState, transaction)) {
                displayChange.sendMessage(player, newState, s -> MekanismLang.BUCKET_MODE.translate(OnOff.of(s, true)));
            }
        }
    }

    @Override
    public <ITEM extends TypedInstance<Item> & DataComponentGetter> Component getScrollTextComponent(ITEM instance) {
        return MekanismLang.BUCKET_MODE.translateColored(EnumColor.GRAY, OnOff.of(getMode(instance), true));
    }
}
