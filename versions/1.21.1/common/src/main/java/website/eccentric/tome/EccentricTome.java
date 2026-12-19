package website.eccentric.tome;

import net.minecraft.resources.ResourceLocation;

public final class EccentricTome {
    public static final String ID = "eccentrictome";

    private EccentricTome() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }
}
