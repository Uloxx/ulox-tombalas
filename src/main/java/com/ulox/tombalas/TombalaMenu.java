package com.ulox.tombalas;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 3x9 sandik ekrani seklinde tombala karti. Vanilla "GENERIC_9x3" menu tipini kullanir,
 * bu yuzden oyuncularin ekstra bir sey kurmasina gerek kalmaz.
 * Kart sadece gosterim icindir: icindeki hicbir esya alinamaz / tasinamaz.
 */
public class TombalaMenu extends AbstractContainerMenu {
	public TombalaMenu(int containerId, Inventory playerInventory, Container card) {
		super(MenuType.GENERIC_9x3, containerId);

		// 27 kart hucresi (3 satir x 9 sutun)
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(card, col + row * 9, 8 + col * 18, 18 + row * 18));
			}
		}

		// Oyuncu envanteri (vanilla sandikla ayni slot sayisi: 27 + 36 = 63)
		this.addStandardInventorySlots(playerInventory, 8, 85);
	}

	@Override
	public void clicked(int slotId, int clickData, ContainerInput containerInput, Player player) {
		// Hicbir tiklama kabul edilmez, kart degistirilemez.
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}
}
