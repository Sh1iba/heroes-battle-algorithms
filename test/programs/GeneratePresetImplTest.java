package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GeneratePresetImplTest {
    private final GeneratePresetImpl generator = new GeneratePresetImpl();

    private Unit type(String name, int health, int attack, int cost) {
        return new Unit(name, name, health, attack, cost, "Melee",
                Map.of("Knight", 1.2), Map.of(), 0, 0);
    }

    @Test
    void prioritizesAttackPerPointOverRawAttack() {
        var army = generator.generate(List.of(type("Knight", 100, 19, 20),
                type("Pikeman", 10, 10, 10)), 20);
        assertEquals(List.of("Pikeman", "Pikeman"),
                army.getUnits().stream().map(Unit::getUnitType).toList());
    }

    @Test
    void breaksAttackTiesByHealthPerPoint() {
        var army = generator.generate(List.of(type("Knight", 30, 20, 20),
                type("Pikeman", 16, 10, 10)), 20);
        assertEquals("Pikeman", army.getUnits().getFirst().getUnitType());
    }

    @Test
    void spendsRemainderOnCheaperUnits() {
        var army = generator.generate(List.of(type("Knight", 10, 20, 10),
                type("Pikeman", 10, 3, 4)), 25);
        assertEquals(24, army.getPoints());
        assertEquals(3, army.getUnits().size());
    }

    @Test
    void respectsTypeLimitsAndPlacesAllUnitsOnDistinctCells() {
        var types = List.of(type("Knight", 20, 10, 30), type("Archer", 10, 8, 20),
                type("Pikeman", 12, 4, 10), type("Swordsman", 15, 5, 15));
        Army army = generator.generate(types, 1500);
        assertEquals(44, army.getUnits().size());
        assertEquals(825, army.getPoints());
        var names = new HashSet<String>();
        var cells = new HashSet<Integer>();
        for (Unit unit : army.getUnits()) {
            assertTrue(names.add(unit.getName()));
            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();
            assertTrue(x >= 0 && x <= 2 && y >= 0 && y < 21);
            assertTrue(cells.add(x * 21 + y));
        }
        for (Unit type : types) {
            assertEquals(11, army.getUnits().stream()
                    .filter(u -> u.getUnitType().equals(type.getUnitType())).count());
        }
    }

    @Test
    void returnsEmptyArmyWhenNothingCanBeBought() {
        var types = List.of(type("Knight", 10, 5, 10));
        assertTrue(generator.generate(types, 0).getUnits().isEmpty());
        assertTrue(generator.generate(types, 9).getUnits().isEmpty());
        assertEquals(0, generator.generate(List.of(), 1500).getPoints());
    }

    @Test
    void unitsDoNotShareMutableState() {
        Unit template = type("Knight", 10, 5, 10);
        var units = generator.generate(List.of(template), 20).getUnits();
        units.getFirst().getAttackBonuses().clear();
        assertFalse(template.getAttackBonuses().isEmpty());
        assertEquals(template.getAttackBonuses(), units.getLast().getAttackBonuses());
    }
}
