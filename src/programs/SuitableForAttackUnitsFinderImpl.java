package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    private static final int HEIGHT = 21;

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        // The game groups units by x, but units block each other at the same y.
        Unit[] front = new Unit[HEIGHT];
        for (List<Unit> row : unitsByRow) {
            for (Unit unit : row) {
                if (!unit.isAlive()) {
                    continue;
                }

                int y = unit.getyCoordinate();
                Unit current = front[y];
                if (current == null || closerToEnemy(unit, current, isLeftArmyTarget)) {
                    front[y] = unit;
                }
            }
        }

        List<Unit> targets = new ArrayList<>();
        for (Unit unit : front) {
            if (unit != null) {
                targets.add(unit);
            }
        }
        return targets;
    }

    private boolean closerToEnemy(Unit unit, Unit current, boolean isLeftArmyTarget) {
        return isLeftArmyTarget
                ? unit.getxCoordinate() > current.getxCoordinate()
                : unit.getxCoordinate() < current.getxCoordinate();
    }
}
