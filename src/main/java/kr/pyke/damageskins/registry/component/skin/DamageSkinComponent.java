package kr.pyke.damageskins.registry.component.skin;

import kr.pyke.damageskins.registry.component.ModComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DamageSkinComponent implements IDamageSkinComponent {
    private final Player player;
    private final Set<String> damageSkinList = new HashSet<>();
    private String selectedDamageSkin = "";

    public DamageSkinComponent(Player player) {
        this.player = player;
    }

    @Override
    public void addSkin(String skinID) {
        if (damageSkinList.contains(skinID)) { return; }

        if (damageSkinList.add(skinID)) {
            ModComponents.DAMAGE_SKIN_POUCH.sync(player);
        }
    }

    @Override
    public void removeSkin(String skinID) {
        if (!damageSkinList.contains(skinID)) { return; }

        if (damageSkinList.remove(skinID)) {
            if (selectedDamageSkin.equals(skinID)) { selectedDamageSkin = ""; }
            ModComponents.DAMAGE_SKIN_POUCH.sync(player);
        }
    }

    @Override
    public void clearSkins() {
        damageSkinList.clear();
        selectedDamageSkin = "";
        ModComponents.DAMAGE_SKIN_POUCH.sync(player);
    }

    @Override
    public boolean hasSkin(String recipeID) {
        return damageSkinList.contains(recipeID);
    }

    @Override
    public List<String> getSkins() {
        return new ArrayList<>(damageSkinList);
    }

    @Override
    public String getSelectedDamageSkin() {
        return selectedDamageSkin;
    }

    @Override
    public void selectDamageSkin(String skinID) {
        if (!damageSkinList.contains(skinID)) { return; }

        selectedDamageSkin = skinID;
        ModComponents.DAMAGE_SKIN_POUCH.sync(player);
    }

    @Override
    public void readFromNbt(CompoundTag compoundTag) {
        damageSkinList.clear();

        ListTag listTag = compoundTag.getList("DamageSkins", ListTag.TAG_STRING);
        listTag.forEach(tag -> damageSkinList.add(tag.getAsString()));
        selectedDamageSkin = compoundTag.getString("SelectedDamageSkin");
    }

    @Override
    public void writeToNbt(CompoundTag compoundTag) {
        ListTag listTag = new ListTag();
        damageSkinList.forEach(skinID -> listTag.add(StringTag.valueOf(skinID)));

        compoundTag.put("DamageSkins", listTag);
        compoundTag.putString("SelectedDamageSkin", selectedDamageSkin);
    }
}
