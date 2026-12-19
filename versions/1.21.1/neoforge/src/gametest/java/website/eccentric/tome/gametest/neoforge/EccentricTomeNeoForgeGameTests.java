package website.eccentric.tome.gametest.neoforge;

import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import website.eccentric.tome.EccentricTome;
import website.eccentric.tome.gametest.EccentricTomeGameTests;

import java.util.Collection;

@GameTestHolder(EccentricTome.ID)
public class EccentricTomeNeoForgeGameTests {
    @GameTestGenerator
    public Collection<TestFunction> tests() {
        return EccentricTomeGameTests.all();
    }
}
