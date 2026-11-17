package com.pereirapvp.pvp.message;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;

public class QuickMessageEntry {

    public int key; 
    public boolean listeningKey = false;

    public Button keyButton;
    public EditBox messageBox;
    public Button addButton;

    public QuickMessageEntry(int key) {
        this.key = key;
    }

    public boolean isEmpty() {
        return key == -1 && messageBox.getValue().trim().isEmpty();
    }
}