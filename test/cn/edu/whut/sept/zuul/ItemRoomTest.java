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
 * 物品、房间物品管理以及 look 命令的单元测试。
 */
public class ItemRoomTest
{
    @Test
    public void itemDefaultsArePickableAndNotMagic() {
        Item item = new Item("book", "an old book", 3);
        assertEquals("book", item.getName());
        assertEquals("an old book", item.getDescription());
        assertEquals(3, item.getWeight());
        assertTrue(item.canBePickedUp());
        assertFalse(item.isMagicCookie());
        assertEquals("book: an old book (weight: 3)", item.getDetail());
    }

    @Test
    public void itemCanBeMarkedUnpickableOrMagic() {
        Item fixed = new Item("statue", "a heavy statue", 50, false);
        assertFalse(fixed.canBePickedUp());
        assertFalse(fixed.isMagicCookie());

        Item cookie = new Item("cookie", "a magic cookie", 1, true, true);
        assertTrue(cookie.canBePickedUp());
        assertTrue(cookie.isMagicCookie());
    }

    @Test(expected = IllegalArgumentException.class)
    public void itemRejectsEmptyName() {
        new Item("  ", "no name", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void itemRejectsNegativeWeight() {
        new Item("book", "negative", -1);
    }

    @Test
    public void roomSupportsArbitraryNumberOfItems() {
        Room room = new Room("in a lab");
        Item laptop = new Item("laptop", "a laptop", 8);
        Item notebook = new Item("notebook", "a notebook", 2);
        Item pen = new Item("pen", "a pen", 1);

        room.addItem(laptop);
        room.addItem(notebook);
        room.addItem(pen);
        room.addItem(null);

        List<Item> items = room.getItems();
        assertEquals(3, items.size());
        assertEquals(11, room.getTotalWeight());
        assertSame(laptop, room.findItem("LAPTOP"));
        assertNotNull(room.findItem("pen"));
    }

    @Test
    public void roomRemoveItemReturnsRemovedItemOrNull() {
        Room room = new Room("in a lab");
        Item book = new Item("book", "a book", 3);
        room.addItem(book);

        assertSame(book, room.removeItem("Book"));
        assertNull(room.findItem("book"));
        assertNull(room.removeItem("book"));
        assertEquals(0, room.getTotalWeight());
    }

    @Test
    public void roomDescriptionListsItemsAndEmptyRoomsReportNone() {
        Room room = new Room("in a lab");
        assertTrue(room.getLongDescription().contains("Items: none"));

        room.addItem(new Item("book", "an old book", 3));
        String description = room.getLongDescription();
        assertTrue(description.contains("You are in a lab."));
        assertTrue(description.contains("book: an old book (weight: 3)"));
    }

    @Test
    public void roomReturnsCopyOfItemList() {
        Room room = new Room("in a lab");
        room.addItem(new Item("book", "a book", 3));
        room.getItems().clear();
        assertEquals(1, room.getItems().size());
    }

    @Test
    public void lookPrintsCurrentRoomItems() throws Exception {
        TestSupport.RunResult result = TestSupport.run("look\nquit\n");
        assertTrue(result.output.contains("You are outside the main entrance of the university."));
        assertTrue(result.output.contains("book: an old, dusty book bound in grey leather (weight: 3)"));
    }

    @Test
    public void lookInLabShowsMultipleItemsAndWeights() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        harness.execute("go", "south");
        harness.clearOutput();
        assertFalse(harness.execute("look"));
        String output = harness.output();
        assertTrue(output.contains("You are in a computing lab."));
        assertTrue(output.contains("laptop: a heavy but sturdy laptop (weight: 8)"));
        assertTrue(output.contains("notebook: a small lined notebook (weight: 2)"));
    }

    @Test
    public void lookDoesNotChangeCurrentRoom() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        harness.execute("go", "east");
        harness.execute("look");
        harness.clearOutput();
        harness.execute("go", "west");
        assertTrue(harness.output().contains("outside the main entrance of the university"));
    }

    @Test
    public void helpListsLookCommand() throws Exception {
        TestSupport.RunResult result = TestSupport.run("help\nquit\n");
        assertTrue(result.output.contains("go  quit  help  look  "));
    }
}
