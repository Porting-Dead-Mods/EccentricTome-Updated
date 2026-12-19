package website.eccentric.tome;

import net.minecraft.resources.Identifier;

public final class EccentricTome {
    public static final String ID = "eccentrictome";

    private EccentricTome() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }
}
