package website.eccentric.tome.gametest.fabric;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import website.eccentric.tome.gametest.EccentricTomeGameTests;

public class EccentricTomeFabricGameTests {
    @GameTest(structure = EccentricTomeGameTests.STRUCTURE, maxTicks = EccentricTomeGameTests.TICKS)
    public void legacyTomeLoads(GameTestHelper helper) {
        EccentricTomeGameTests.legacyTomeLoads(helper);
    }

    @GameTest(structure = EccentricTomeGameTests.STRUCTURE, maxTicks = EccentricTomeGameTests.TICKS)
    public void unreadableBooksAreSkipped(GameTestHelper helper) {
        EccentricTomeGameTests.unreadableBooksAreSkipped(helper);
    }

    @GameTest(structure = EccentricTomeGameTests.STRUCTURE, maxTicks = EccentricTomeGameTests.TICKS)
    public void identicalTomesMatch(GameTestHelper helper) {
        EccentricTomeGameTests.identicalTomesMatch(helper);
    }

    @GameTest(structure = EccentricTomeGameTests.STRUCTURE, maxTicks = EccentricTomeGameTests.TICKS)
    public void legacyActiveBookReverts(GameTestHelper helper) {
        EccentricTomeGameTests.legacyActiveBookReverts(helper);
    }

    @GameTest(structure = EccentricTomeGameTests.STRUCTURE, maxTicks = EccentricTomeGameTests.TICKS)
    public void renamedTomeKeepsName(GameTestHelper helper) {
        EccentricTomeGameTests.renamedTomeKeepsName(helper);
    }

    @GameTest(structure = EccentricTomeGameTests.STRUCTURE, maxTicks = EccentricTomeGameTests.TICKS)
    public void activeBookChangesAreKept(GameTestHelper helper) {
        EccentricTomeGameTests.activeBookChangesAreKept(helper);
    }

    @GameTest(structure = EccentricTomeGameTests.STRUCTURE, maxTicks = EccentricTomeGameTests.TICKS)
    public void shiftTossDetachesBook(GameTestHelper helper) {
        EccentricTomeGameTests.shiftTossDetachesBook(helper);
    }

    @GameTest(structure = EccentricTomeGameTests.STRUCTURE, maxTicks = EccentricTomeGameTests.TICKS)
    public void serverPlayerTossDetachesBook(GameTestHelper helper) {
        EccentricTomeGameTests.serverPlayerTossDetachesBook(helper);
    }

    @GameTest(structure = EccentricTomeGameTests.STRUCTURE, maxTicks = EccentricTomeGameTests.TICKS)
    public void attachmentRules(GameTestHelper helper) {
        EccentricTomeGameTests.attachmentRules(helper);
    }

    @GameTest(structure = EccentricTomeGameTests.STRUCTURE, maxTicks = EccentricTomeGameTests.TICKS)
    public void configFileFormat(GameTestHelper helper) {
        EccentricTomeGameTests.configFileFormat(helper);
    }
}
