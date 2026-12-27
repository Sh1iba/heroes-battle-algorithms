package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Program;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(5)
class SimulateBattleImplTest {
    private final List<String> log = new ArrayList<>();
    private final SimulateBattleImpl battle = new SimulateBattleImpl((unit, target) ->
            log.add(unit.getName() + ">" + (target == null ? "-" : target.getName())));

    private Unit fighter(String name, int attack, Supplier<Unit> action) {
        Unit fighter = new Unit(name, "Knight", 10, attack, 1, "Melee", Map.of(), Map.of(), 0, 0);
        fighter.setProgram(new Program(fighter, null, null, null) {
            @Override
            public Unit attack() {
                return action.get();
            }
        });
        return fighter;
    }

    private Unit idle(String name, int attack) {
        return fighter(name, attack, () -> null);
    }

    private Army army(Unit... units) {
        return new Army(List.of(units));
    }

    @Test
    void alternatesBySideAndFinishesRemainingTurns() throws InterruptedException {
        battle.simulate(army(idle("A", 2), idle("B", 8), idle("C", 4)),
                army(idle("D", 1), idle("E", 12)));
        assertEquals(List.of("B>-", "E>-", "C>-", "D>-", "A>-"), log);
    }

    @Test
    void nextLivingOpponentReplacesKilledFighter() throws InterruptedException {
        Unit first = idle("first", 10);
        Unit second = idle("second", 5);
        Unit killer = fighter("killer", 7, () -> {
            Unit target = first.isAlive() ? first : second;
            target.setAlive(false);
            return target;
        });
        battle.simulate(army(killer, idle("ally", 1)), army(first, second));
        assertEquals(List.of("killer>first", "second>-", "ally>-", "killer>second"), log);
    }

    @Test
    void repeatsRoundsUntilLastEnemyDies() throws InterruptedException {
        Unit target = idle("B", 2);
        Unit attacker = fighter("A", 5, () -> {
            target.setHealth(target.getHealth() - 4);
            target.setAlive(target.getHealth() > 0);
            return target;
        });
        battle.simulate(army(attacker), army(target));
        assertEquals(List.of("A>B", "B>-", "A>B", "B>-", "A>B"), log);
    }

    @Test
    void simultaneousDeathsEndBattleAfterLogging() throws InterruptedException {
        Unit target = idle("B", 4);
        Unit attacker = idle("A", 4);
        attacker.setProgram(new Program(attacker, null, null, null) {
            @Override
            public Unit attack() {
                attacker.setAlive(false);
                target.setAlive(false);
                return target;
            }
        });
        battle.simulate(army(attacker), army(target));
        assertEquals(List.of("A>B"), log);
    }

    @Test
    void ignoresEmptyOrDefeatedArmy() throws InterruptedException {
        Unit dead = idle("dead", 10);
        dead.setAlive(false);
        battle.simulate(army(), army(idle("A", 5)));
        battle.simulate(army(idle("B", 5)), army(dead));
        assertTrue(log.isEmpty());
    }

    @Test
    void stopsIfHitsDoNoDamage() throws InterruptedException {
        Unit target = idle("B", 1);
        battle.simulate(army(fighter("A", 1, () -> target)), army(target));
        assertEquals(List.of("A>B", "B>-"), log);
    }

    @Test
    void propagatesInterruption() {
        Unit attacker = idle("A", 1);
        attacker.setProgram(new Program(attacker, null, null, null) {
            @Override
            public Unit attack() throws InterruptedException {
                throw new InterruptedException();
            }
        });
        assertThrows(InterruptedException.class, () -> battle.simulate(army(attacker), army(idle("B", 1))));
    }

    @Test
    void handlesTenThousandTurnsWithoutTargets() throws InterruptedException {
        List<Unit> units = new ArrayList<>();
        for (int i = 0; i < 10_000; i++) {
            units.add(idle("unit" + i, i % 23));
        }
        battle.simulate(new Army(units), army(idle("enemy", 1)));
        assertEquals(10_001, log.size());
    }
}
