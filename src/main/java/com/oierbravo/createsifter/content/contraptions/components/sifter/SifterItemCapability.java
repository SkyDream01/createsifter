package com.oierbravo.createsifter.content.contraptions.components.sifter;

import com.simibubi.create.foundation.item.ItemStackHandler;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.List;

public final class SifterItemCapability implements ResourceHandler<ItemResource> {
    private final AbstractSifterBlockEntity sifter;
    private final SnapshotJournal<List<ItemStack>> journal = new SnapshotJournal<>() {
        @Override
        protected List<ItemStack> createSnapshot() {
            List<ItemStack> stacks = new ArrayList<>(size());
            for (int index = 0; index < size(); index++)
                stacks.add(stack(index).copy());
            return stacks;
        }

        @Override
        protected void revertToSnapshot(List<ItemStack> snapshot) {
            for (int index = 0; index < snapshot.size(); index++)
                inventory(index).setStackInSlot(slot(index), snapshot.get(index));
        }

        @Override
        protected void onRootCommit(List<ItemStack> snapshot) {
            sifter.notifyUpdate();
        }
    };

    SifterItemCapability(AbstractSifterBlockEntity sifter) {
        this.sifter = sifter;
    }

    @Override
    public int size() {
        return sifter.getOutputInventory().getSlots() + 2;
    }

    @Override
    public ItemResource getResource(int index) {
        return ItemResource.of(stack(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return stack(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        int slotLimit = inventory(index).getSlotLimit(slot(index));
        return resource.isEmpty() ? slotLimit : Math.min(slotLimit, resource.toStack(1).getMaxStackSize());
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return index == 0 && sifter.hasMesh()
                || index == size() - 1 && !resource.isEmpty() && sifter.isValidMesh(resource.toStack(1));
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0 || !isValid(index, resource))
            return 0;

        ItemStackHandler inventory = inventory(index);
        int slot = slot(index);
        ItemStack offered = resource.toStack(amount);
        int inserted = amount - inventory.insertItem(slot, offered, true).getCount();
        if (inserted > 0) {
            journal.updateSnapshots(transaction);
            inventory.insertItem(slot, offered, false);
        }
        return inserted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (index == 0 || index == size() - 1 || resource.isEmpty() || !resource.matches(stack(index)))
            return 0;

        ItemStackHandler inventory = inventory(index);
        int slot = slot(index);
        int extracted = inventory.extractItem(slot, amount, true).getCount();
        if (extracted > 0) {
            journal.updateSnapshots(transaction);
            inventory.extractItem(slot, extracted, false);
        }
        return extracted;
    }

    private ItemStack stack(int index) {
        return inventory(index).getStackInSlot(slot(index));
    }

    private ItemStackHandler inventory(int index) {
        if (index == 0)
            return sifter.getInputInventory();
        if (index == size() - 1)
            return sifter.getMeshInventory();
        return sifter.getOutputInventory();
    }

    private int slot(int index) {
        return index == size() - 1 ? 0 : Math.max(0, index - 1);
    }
}
