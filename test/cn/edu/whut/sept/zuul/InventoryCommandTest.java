package cn.edu.whut.sept.zuul;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * take、drop、items、eat 命令以及魔法饼干功能的集成测试。
 */
public class InventoryCommandTest
{
    @Test
    public void takeMovesItemFromRoomToPlayer() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        Room room = harness.game.getPlayer().getCurrentRoom();

        harness.clearOutput();
        assertFalse(harness.execute("take", "book"));
        assertTrue(harness.output().contains("You take the book"));
        assertTrue(harness.game.getPlayer().hasItem("book"));
        assertNull(room.findItem("book"));
        assertEquals(3, harness.game.getPlayer().getTotalWeight());
    }

    @Test
    public void takeHandlesMissingArgumentsAndItems() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        harness.clearOutput();
        harness.execute("take");
        assertTrue(harness.output().contains("Take what?"));

        harness.clearOutput();
        harness.execute("take", "key");
        assertTrue(harness.output().contains("There is no key here."));
    }

    @Test
    public void takeRejectsUnpickableItem() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        harness.execute("go", "south");
        harness.execute("go", "east");
        harness.clearOutput();

        harness.execute("take", "cabinet");
        assertTrue(harness.output().contains("You cannot pick up the cabinet."));
        assertNotNull(harness.game.getPlayer().getCurrentRoom().findItem("cabinet"));
        assertFalse(harness.game.getPlayer().hasItem("cabinet"));
    }

    @Test
    public void takeTooHeavyItemShowsWarningAndKeepsItemInRoom() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();

        harness.execute("go", "south");
        harness.execute("take", "laptop");
        harness.execute("take", "notebook");
        assertEquals(10, harness.game.getPlayer().getTotalWeight());

        harness.execute("go", "north");
        harness.clearOutput();
        harness.execute("take", "book");
        String output = harness.output();
        assertTrue(output.contains("The book is too heavy!"));
        assertTrue(output.contains("at most 10 units"));
        assertTrue(output.contains("current load is 10"));
        assertNotNull(harness.game.getPlayer().getCurrentRoom().findItem("book"));
        assertFalse(harness.game.getPlayer().hasItem("book"));
    }

    @Test
    public void dropSingleItemReturnsItToRoom() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        harness.execute("take", "book");
        harness.clearOutput();

        harness.execute("drop", "book");
        assertTrue(harness.output().contains("You drop the book."));
        assertFalse(harness.game.getPlayer().hasItem("book"));
        assertNotNull(harness.game.getPlayer().getCurrentRoom().findItem("book"));
        assertEquals(0, harness.game.getPlayer().getTotalWeight());
    }

    @Test
    public void dropHandlesMissingArgumentsAndItems() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        harness.clearOutput();
        harness.execute("drop");
        assertTrue(harness.output().contains("Drop what?"));

        harness.clearOutput();
        harness.execute("drop", "key");
        assertTrue(harness.output().contains("You are not carrying the key."));
    }

    @Test
    public void dropAllMovesEveryCarriedItemToCurrentRoom() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        harness.execute("take", "book");
        harness.execute("go", "south");
        harness.execute("take", "notebook");
        Room lab = harness.game.getPlayer().getCurrentRoom();
        harness.clearOutput();

        harness.execute("drop", "all");
        String output = harness.output();
        assertTrue(output.contains("You drop all your items: book, notebook."));
        assertTrue(harness.game.getPlayer().getInventory().isEmpty());
        assertNotNull(lab.findItem("book"));
        assertNotNull(lab.findItem("notebook"));
    }

    @Test
    public void dropAllWithEmptyInventoryShowsHint() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        harness.clearOutput();
        harness.execute("drop", "all");
        assertTrue(harness.output().contains("You are not carrying anything."));
    }

    @Test
    public void itemsShowsRoomAndCarriedWeights() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        harness.execute("take", "book");
        Room room = harness.game.getPlayer().getCurrentRoom();
        harness.clearOutput();

        harness.execute("items");
        String output = harness.output();
        assertTrue(output.contains("Items in the room:"));
        assertTrue(output.contains("Total room weight: " + room.getTotalWeight()));
        assertTrue(output.contains("Items you are carrying:"));
        assertTrue(output.contains("book: an old, dusty book bound in grey leather (weight: 3)"));
        assertTrue(output.contains("Total carried weight: 3 / 10"));
    }

    @Test
    public void itemsReportsEmptyRoomAndInventory() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        Room emptyRoom = null;
        for (Room room : harness.game.getRooms()) {
            if (room.getItems().isEmpty()) {
                emptyRoom = room;
                break;
            }
        }
        assertNotNull(emptyRoom);
        harness.game.getPlayer().moveTo(emptyRoom);
        harness.clearOutput();
        harness.execute("items");
        String output = harness.output();
        assertTrue(output.contains("Total room weight: 0"));
        assertTrue(output.contains("Total carried weight: 0 / 10"));
        assertTrue(output.contains("none"));
    }

    @Test
    public void eatValidatesArgumentsAndOwnership() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        harness.clearOutput();
        harness.execute("eat");
        assertTrue(harness.output().contains("Eat what?"));

        harness.clearOutput();
        harness.execute("eat", "apple");
        assertTrue(harness.output().contains("You can only eat a magic cookie."));

        harness.clearOutput();
        harness.execute("eat", "cookie");
        assertTrue(harness.output().contains("You don't have a magic cookie."));
    }

    @Test
    public void magicCookieExistsInExactlyOneRoom() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        int magicCookies = 0;
        for (Room room : harness.game.getRooms()) {
            for (Item item : room.getItems()) {
                if (item.isMagicCookie()) {
                    magicCookies++;
                    assertEquals("cookie", item.getName());
                    assertEquals(1, item.getWeight());
                }
            }
        }
        assertEquals(1, magicCookies);
    }

    @Test
    public void eatingMagicCookieIncreasesCapacityAndAllowsHeavierLoad() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        Room cookieRoom = findMagicCookieRoom(harness.game);
        assertNotNull(cookieRoom);
        harness.game.getPlayer().moveTo(cookieRoom);

        harness.clearOutput();
        harness.execute("take", "cookie");
        assertTrue(harness.output().contains("You take the cookie"));
        assertTrue(harness.game.getPlayer().hasItem("cookie"));

        harness.clearOutput();
        harness.execute("eat", "cookie");
        assertTrue(harness.output().contains("Your carrying capacity increases to 20."));
        assertEquals(20, harness.game.getPlayer().getMaxWeight());
        assertFalse(harness.game.getPlayer().hasItem("cookie"));
        assertEquals(0, harness.game.getPlayer().getTotalWeight());

        harness.clearOutput();
        harness.execute("eat", "cookie");
        assertTrue(harness.output().contains("You don't have a magic cookie."));

        // 吃掉饼干后可携带超过原上限的组合
        harness.game.getPlayer().moveTo(findRoom(harness.game, "in a computing lab"));
        harness.execute("take", "laptop");
        harness.execute("take", "notebook");
        harness.game.getPlayer().moveTo(findRoom(harness.game, "outside the main entrance of the university"));
        harness.clearOutput();
        harness.execute("take", "book");
        assertTrue(harness.output().contains("You take the book"));
        assertEquals(13, harness.game.getPlayer().getTotalWeight());
    }

    @Test
    public void eatingPlainCookieDoesNotIncreaseCapacity() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        Room plainRoom = null;
        for (Room room : harness.game.getRooms()) {
            if (room.findItem("cookie") == null) {
                plainRoom = room;
                break;
            }
        }
        assertNotNull(plainRoom);
        plainRoom.addItem(new Item("cookie", "a plain cookie", 1));
        harness.game.getPlayer().moveTo(plainRoom);

        harness.execute("take", "cookie");
        harness.clearOutput();
        harness.execute("eat", "cookie");
        assertTrue(harness.output().contains("That cookie is not magical."));
        assertEquals(Player.DEFAULT_MAX_WEIGHT, harness.game.getPlayer().getMaxWeight());
    }

    @Test
    public void helpListsInventoryCommands() throws Exception {
        TestSupport.RunResult result = TestSupport.run("help\nquit\n");
        assertTrue(result.output.contains("go  quit  help  look  back  take  drop  items  eat  "));
    }

    private Room findMagicCookieRoom(Game game) {
        for (Room room : game.getRooms()) {
            for (Item item : room.getItems()) {
                if (item.isMagicCookie()) {
                    return room;
                }
            }
        }
        return null;
    }

    private Room findRoom(Game game, String description) {
        for (Room room : game.getRooms()) {
            if (description.equals(room.getShortDescription())) {
                return room;
            }
        }
        return null;
    }
}
