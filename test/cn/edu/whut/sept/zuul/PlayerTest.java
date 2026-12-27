package cn.edu.whut.sept.zuul;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

/**
 * Player 类的单元测试：位置、背包、负重限制、丢弃物品与魔法饼干。
 */
public class PlayerTest
{
    @Test
    public void playerStoresNameRoomAndDefaults() {
        Room room = new Room("in a lab");
        Player player = new Player("Alice", room);
        assertEquals("Alice", player.getName());
        assertSame(room, player.getCurrentRoom());
        assertEquals(Player.DEFAULT_MAX_WEIGHT, player.getMaxWeight());
        assertEquals(0, player.getTotalWeight());
        assertTrue(player.getInventory().isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void playerRejectsEmptyName() {
        new Player("  ", new Room("in a lab"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void playerRejectsNullRoom() {
        new Player("Alice", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void playerRejectsNegativeMaxWeight() {
        new Player("Alice", new Room("in a lab"), -1);
    }

    @Test
    public void playerCanMoveToAnotherRoom() {
        Room lab = new Room("in a lab");
        Room pub = new Room("in the pub");
        Player player = new Player("Alice", lab);
        player.moveTo(pub);
        assertSame(pub, player.getCurrentRoom());
    }

    @Test(expected = IllegalArgumentException.class)
    public void playerRejectsMovingToNullRoom() {
        Player player = new Player("Alice", new Room("in a lab"));
        player.moveTo(null);
    }

    @Test
    public void playerPicksUpAndDropsItems() {
        Player player = new Player("Alice", new Room("in a lab"));
        Item book = new Item("book", "an old book", 3);
        Item notebook = new Item("notebook", "a notebook", 2);

        assertTrue(player.pickUp(book));
        assertTrue(player.pickUp(notebook));
        assertEquals(2, player.getInventory().size());
        assertEquals(5, player.getTotalWeight());
        assertTrue(player.hasItem("book"));
        assertSame(notebook, player.findItem("NOTEBOOK"));

        Item removed = player.removeItem("book");
        assertSame(book, removed);
        assertFalse(player.hasItem("book"));
        assertNull(player.removeItem("book"));
        assertEquals(2, player.getTotalWeight());
    }

    @Test
    public void playerReturnsInventoryCopy() {
        Player player = new Player("Alice", new Room("in a lab"));
        player.pickUp(new Item("book", "an old book", 3));
        player.getInventory().clear();
        assertEquals(1, player.getInventory().size());
    }

    @Test
    public void playerRejectsUnpickableNullAndTooHeavyItems() {
        Player player = new Player("Alice", new Room("in a lab"), 5);
        assertFalse(player.pickUp(null));
        assertFalse(player.pickUp(new Item("statue", "a statue", 1, false)));
        assertFalse(player.pickUp(new Item("laptop", "a laptop", 8)));
        assertTrue(player.getInventory().isEmpty());
        assertFalse(player.canCarry(null));
    }

    @Test
    public void playerWeightLimitAllowsExactBoundary() {
        Player player = new Player("Alice", new Room("in a lab"), 5);
        Item book = new Item("book", "an old book", 3);
        Item notebook = new Item("notebook", "a notebook", 2);
        Item pen = new Item("pen", "a pen", 1);

        assertTrue(player.pickUp(book));
        assertTrue(player.pickUp(notebook));
        assertEquals(5, player.getTotalWeight());
        assertFalse(player.canCarry(pen));
        assertFalse(player.pickUp(pen));
    }

    @Test
    public void dropAllReturnsAllItemsAndClearsInventory() {
        Player player = new Player("Alice", new Room("in a lab"));
        Item book = new Item("book", "an old book", 3);
        Item notebook = new Item("notebook", "a notebook", 2);
        player.pickUp(book);
        player.pickUp(notebook);

        List<Item> dropped = player.dropAll();
        assertEquals(2, dropped.size());
        assertTrue(player.getInventory().isEmpty());
        assertEquals(0, player.getTotalWeight());
    }

    @Test
    public void eatingMagicCookieIncreasesMaxWeight() {
        Player player = new Player("Alice", new Room("in a lab"), 5);
        Item cookie = new Item("cookie", "a magic cookie", 1, true, true);
        assertTrue(player.pickUp(cookie));

        assertTrue(player.eatMagicCookie());
        assertEquals(5 + Player.MAGIC_COOKIE_BONUS, player.getMaxWeight());
        assertFalse(player.hasItem("cookie"));
        assertEquals(0, player.getTotalWeight());
        assertFalse(player.eatMagicCookie());
    }

    @Test
    public void eatingWithoutMagicCookieFails() {
        Player player = new Player("Alice", new Room("in a lab"), 5);
        player.pickUp(new Item("book", "an old book", 3));
        assertFalse(player.eatMagicCookie());
        assertEquals(5, player.getMaxWeight());
        assertNotNull(player.findItem("book"));
    }

    @Test
    public void increaseMaxWeightValidatesDelta() {
        Player player = new Player("Alice", new Room("in a lab"), 5);
        player.increaseMaxWeight(3);
        assertEquals(8, player.getMaxWeight());
    }

    @Test(expected = IllegalArgumentException.class)
    public void increaseMaxWeightRejectsNonPositiveDelta() {
        Player player = new Player("Alice", new Room("in a lab"), 5);
        player.increaseMaxWeight(0);
    }
}
