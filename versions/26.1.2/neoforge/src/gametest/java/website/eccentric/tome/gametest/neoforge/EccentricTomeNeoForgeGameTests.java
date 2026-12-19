package website.eccentric.tome.gametest.neoforge;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import website.eccentric.tome.EccentricTome;
import website.eccentric.tome.gametest.EccentricTomeGameTests;

@EventBusSubscriber(modid = EccentricTome.ID)
public final class EccentricTomeNeoForgeGameTests {
    private EccentricTomeNeoForgeGameTests() {
    }

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, registry -> EccentricTomeGameTests.all()
                .forEach(test -> registry.register(EccentricTome.id(test.name()), test.test())));
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(EccentricTome.id("default"));
        Identifier structure = Identifier.parse(EccentricTomeGameTests.STRUCTURE);
        for (EccentricTomeGameTests.Case test : EccentricTomeGameTests.all()) {
            Identifier id = EccentricTome.id(test.name());
            TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, structure, EccentricTomeGameTests.TICKS, 0, true);
            event.registerTest(id, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id), data));
        }
    }
}
