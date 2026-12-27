package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class
SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    public SimulateBattleImpl() {
    }

    SimulateBattleImpl(PrintBattleLog printBattleLog) {
        this.printBattleLog = printBattleLog;
    }

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        Side player = new Side(playerArmy);
        Side computer = new Side(computerArmy);

        while (player.prepareRound() && computer.prepareRound()) {
            while (player.hasTurn() || computer.hasTurn()) {
                attack(player, computer);
                if (player.alive == 0 || computer.alive == 0) {
                    return;
                }
                attack(computer, player);
                if (player.alive == 0 || computer.alive == 0) {
                    return;
                }
            }
            if (!player.changed() && !computer.changed()) {
                return;
            }
        }
    }

    private void attack(Side side, Side enemy) throws InterruptedException {
        if (!side.hasTurn()) {
            return;
        }
        Unit attacker = side.turns.remove();
        Unit target = attacker.getProgram().attack();
        if (!attacker.isAlive()) {
            side.alive--;
        }
        if (target != null && target != attacker && !target.isAlive()) {
            enemy.alive--;
        }
        if (printBattleLog != null) {
            printBattleLog.printBattleLog(attacker, target);
        }
    }

    private static class Side {
        private final List<Unit> units;
        private final ArrayDeque<Unit> turns = new ArrayDeque<>();
        private int alive;
        private long health;

        Side(Army army) {
            units = new ArrayList<>(army.getUnits());
        }

        boolean prepareRound() {
            units.removeIf(unit -> !unit.isAlive());
            units.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
            alive = units.size();
            health = totalHealth();
            for (Unit unit : units) {
                if (unit.getProgram() != null) {
                    turns.add(unit);
                }
            }
            return alive > 0;
        }

        boolean hasTurn() {
            while (!turns.isEmpty() && !turns.peek().isAlive()) {
                turns.remove();
            }
            return !turns.isEmpty();
        }

        boolean changed() {
            return alive != units.size() || health != totalHealth();
        }

        private long totalHealth() {
            long sum = 0;
            for (Unit unit : units) {
                sum += unit.getHealth();
            }
            return sum;
        }
    }
}
