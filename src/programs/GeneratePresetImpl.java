package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int TYPE_LIMIT = 11;
    private static final int HEIGHT = 21;
    private static final int COLUMNS = 3;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> types = new ArrayList<>(unitList);
        types.removeIf(unit -> unit.getCost() <= 0 || unit.getCost() > maxPoints);
        types.sort(this::compareEfficiency);

        List<Unit> units = new ArrayList<>();
        int remaining = maxPoints;
        for (Unit type : types) {
            int count = Math.min(TYPE_LIMIT, remaining / type.getCost());
            count = Math.min(count, COLUMNS * HEIGHT - units.size());
            for (int i = 1; i <= count; i++) {
                units.add(createUnit(type, i, units.size()));
            }
            remaining -= count * type.getCost();
            if (remaining == 0 || units.size() == COLUMNS * HEIGHT) {
                break;
            }
        }

        Army army = new Army();
        army.setUnits(units);
        army.setPoints(maxPoints - remaining);
        return army;
    }

    private int compareEfficiency(Unit a, Unit b) {
        int attack = Long.compare((long) b.getBaseAttack() * a.getCost(),
                (long) a.getBaseAttack() * b.getCost());
        if (attack != 0) {
            return attack;
        }
        return Long.compare((long) b.getHealth() * a.getCost(),
                (long) a.getHealth() * b.getCost());
    }

    private Unit createUnit(Unit type, int number, int position) {
        int x = COLUMNS - 1 - position / HEIGHT;
        int y = position % HEIGHT;
        return new Unit(type.getUnitType() + " " + number, type.getUnitType(),
                type.getHealth(), type.getBaseAttack(), type.getCost(), type.getAttackType(),
                new HashMap<>(type.getAttackBonuses()), new HashMap<>(type.getDefenceBonuses()), x, y);
    }
}
