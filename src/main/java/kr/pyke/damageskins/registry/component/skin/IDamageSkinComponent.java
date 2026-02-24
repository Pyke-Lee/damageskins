package kr.pyke.damageskins.registry.component.skin;

import dev.onyxstudios.cca.api.v3.component.ComponentV3;
import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;

import java.util.List;

public interface IDamageSkinComponent extends ComponentV3, AutoSyncedComponent {
    void addSkin(String skinID);
    void removeSkin(String skinID);
    void clearSkins();
    boolean hasSkin(String skinID);
    List<String> getSkins();

    String getSelectedDamageSkin();
    void selectDamageSkin(String skinID);
}
