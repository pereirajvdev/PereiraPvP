package com.pereirapvp.pvp.message;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;

/** One editable row of the quick messages page: the key, its text and the add/remove button. */
public class QuickMessageEntry {

    /** GLFW key code, or -1 while no key has been chosen. */
    public int key;
    public boolean listeningKey = false;

    public Button keyButton;
    public EditBox messageBox;
    public Button addButton;

    public QuickMessageEntry(int key) {
        this.key = key;
    }
}
