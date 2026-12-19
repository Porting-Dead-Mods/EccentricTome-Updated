package website.eccentric.tome.gametest.fabric;

import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import website.eccentric.tome.gametest.EccentricTomeGameTests;

import java.util.Collection;

public class EccentricTomeFabricGameTests {
    @GameTestGenerator
    public Collection<TestFunction> tests() {
        return EccentricTomeGameTests.all();
    }
}
