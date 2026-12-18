package com.rezeromod.client.gui;

import com.rezeromod.entity.EntityRem;
import com.rezeromod.network.ModNetwork;
import com.rezeromod.network.PacketRemAction;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public class GuiRemInteract extends GuiScreen {

    private final EntityRem rem;

    public GuiRemInteract(EntityRem rem) {
        this.rem = rem;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int cx = this.width / 2;
        int cy = this.height / 2;

        this.buttonList.add(new GuiButton(EntityRem.ACTION_PAT, cx - 75, cy - 32, 150, 20, "Погладить"));
        this.buttonList.add(new GuiButton(EntityRem.ACTION_KISS, cx - 75, cy - 6, 150, 20, "Поцеловать"));
        this.buttonList.add(new GuiButton(EntityRem.ACTION_INTIMATE, cx - 75, cy + 20, 150, 20, "Трахнуть"));
        this.buttonList.add(new GuiButton(0, cx - 75, cy + 50, 150, 20, "Закрыть"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id != 0 && this.rem != null && this.rem.isEntityAlive()) {
            ModNetwork.INSTANCE.sendToServer(new PacketRemAction(this.rem.getEntityId(), button.id));
        }
        this.mc.displayGuiScreen(null);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int cx = this.width / 2;
        int cy = this.height / 2;

        // Полупрозрачная карточка меню
        drawRect(cx - 95, cy - 72, cx + 95, cy + 80, 0xCC161822);
        drawHorizontalLine(cx - 95, cx + 95, cy - 72, 0xFF7EC8E3);
        drawHorizontalLine(cx - 95, cx + 95, cy + 80, 0xFF7EC8E3);

        drawCenteredString(this.fontRenderer, "§bРем", cx, cy - 62, 0xFFFFFF);
        drawCenteredString(
            this.fontRenderer,
            "§7Привязанность: §d" + this.rem.getAffection() + " / 100",
            cx,
            cy - 48,
            0xFFFFFF
        );

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
