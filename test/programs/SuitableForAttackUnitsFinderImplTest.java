package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SuitableForAttackUnitsFinderImplTest {
    private final SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();

    private Unit unit(int x, int y) {
        return new Unit("unit-" + x + "-" + y, "Archer", 10, 5, 1, "Ranged",
                Map.of(), Map.of(), x, y);
    }

    @Test
    void selectsRightmostUnitOfLeftArmyRegardlessOfInputOrder() {
        Unit front = unit(2, 4);
        var rows = List.of(List.of(unit(0, 4)), List.of(front), List.of(unit(1, 4)));
        assertEquals(List.of(front), finder.getSuitableUnits(rows, true));
    }

    @Test
    void selectsLeftmostUnitOfRightArmyAcrossGap() {
        Unit front = unit(24, 5);
        var rows = List.of(List.of(unit(26, 5)), List.<Unit>of(), List.of(front));
        assertEquals(List.of(front), finder.getSuitableUnits(rows, false));
    }

    @Test
    void deadUnitDoesNotShieldAnotherUnit() {
        Unit dead = unit(2, 10);
        dead.setAlive(false);
        Unit behind = unit(1, 10);
        assertEquals(List.of(behind), finder.getSuitableUnits(List.of(List.of(dead), List.of(behind)), true));
    }

    @Test
    void bothEdgesOfTheBoardAreIndependent() {
        Unit top = unit(1, 0);
        Unit bottom = unit(1, 20);
        var targets = finder.getSuitableUnits(List.of(List.of(bottom, top)), true);
        assertEquals(2, targets.size());
        assertTrue(targets.containsAll(List.of(top, bottom)));
    }

    @Test
    void emptyArmyHasNoTargets() {
        assertTrue(finder.getSuitableUnits(List.of(), true).isEmpty());
        assertTrue(finder.getSuitableUnits(List.of(List.of(), List.of(), List.of()), false).isEmpty());
    }

    @Test
    void noLivingUnitsRemain() {
        Unit dead = unit(25, 7);
        dead.setAlive(false);
        assertTrue(finder.getSuitableUnits(List.of(List.of(dead)), false).isEmpty());
    }
}
