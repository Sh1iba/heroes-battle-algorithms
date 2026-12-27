package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UnitTargetPathFinderImplTest {
    private final UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();

    private Unit unit(int x, int y) {
        return new Unit("unit-" + x + "-" + y, "Knight", 10, 5, 1, "Melee",
                Map.of(), Map.of(), x, y);
    }

    private void checkPath(Unit start, Unit end, List<Unit> obstacles, int steps) {
        List<Unit> units = new ArrayList<>(obstacles);
        units.add(start);
        units.add(end);
        List<Edge> path = finder.getTargetPath(start, end, units);
        assertEquals(steps + 1, path.size());
        assertEquals(start.getxCoordinate(), path.getFirst().getX());
        assertEquals(start.getyCoordinate(), path.getFirst().getY());
        assertEquals(end.getxCoordinate(), path.getLast().getX());
        assertEquals(end.getyCoordinate(), path.getLast().getY());
        Edge previous = null;
        for (Edge cell : path) {
            int x = cell.getX();
            int y = cell.getY();
            assertTrue(x >= 0 && x < 27 && y >= 0 && y < 21);
            for (Unit obstacle : obstacles) {
                assertFalse(obstacle.isAlive() && obstacle.getxCoordinate() == x && obstacle.getyCoordinate() == y);
            }
            if (previous != null) {
                assertEquals(1, Math.max(Math.abs(x - previous.getX()), Math.abs(y - previous.getY())));
            }
            previous = cell;
        }
    }

    @Test
    void includesBothEndsOfAdjacentDiagonal() {
        checkPath(unit(1, 1), unit(0, 0), List.of(), 1);
    }

    @Test
    void samePositionNeedsNoMoves() {
        checkPath(unit(4, 6), unit(4, 6), List.of(), 0);
    }

    @Test
    void crossesBoardBetweenOppositeCorners() {
        checkPath(unit(26, 20), unit(0, 0), List.of(), 26);
    }

    @Test
    void findsShortestDetourAroundWall() {
        checkPath(unit(0, 0), unit(2, 0), List.of(unit(1, 0), unit(1, 1)), 4);
    }

    @Test
    void cannotReachSurroundedTarget() {
        var blocked = List.of(unit(25, 20), unit(25, 19), unit(26, 19));
        assertTrue(finder.getTargetPath(unit(0, 0), unit(26, 20), blocked).isEmpty());
    }

    @Test
    void deadUnitDoesNotBlockDiagonal() {
        Unit dead = unit(1, 1);
        dead.setAlive(false);
        checkPath(unit(0, 0), unit(2, 2), List.of(dead), 2);
    }

    @Test
    void cannotWrapAroundBoardEdges() {
        checkPath(unit(26, 0), unit(0, 1), List.of(), 26);
    }

    @Test
    void shortestDistanceOnEmptyBoardMatchesChebyshevDistance() {
        for (int y = 0; y < 21; y++) {
            for (int x = 0; x < 27; x++) {
                checkPath(unit(13, 10), unit(x, y), List.of(), Math.max(Math.abs(x - 13), Math.abs(y - 10)));
            }
        }
    }
}
