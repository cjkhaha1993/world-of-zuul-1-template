package cn.edu.whut.sept.zuul;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * 传送房间功能的单元测试与集成测试。
 */
public class TransportRoomTest
{
    @Test
    public void roomTransportFlagDefaultsFalseAndCanBeSet() {
        Room room = new Room("in a chamber");
        assertFalse(room.isTransport());
        room.setTransport(true);
        assertTrue(room.isTransport());
        room.setTransport(false);
        assertFalse(room.isTransport());
    }

    @Test
    public void gameContainsExactlyOneTransportRoom() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness();
        int transportRooms = 0;
        for (Room room : harness.game.getRooms()) {
            if (room.isTransport()) {
                transportRooms++;
                assertEquals("in a mysterious teleport chamber", room.getShortDescription());
            }
        }
        assertEquals(1, transportRooms);
    }

    @Test
    public void enteringTransportRoomTeleportsPlayerElsewhere() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness(42L);
        Room transport = findTransportRoom(harness.game);

        harness.execute("go", "south");
        harness.execute("go", "east");
        Room office = harness.game.getPlayer().getCurrentRoom();
        harness.clearOutput();

        harness.execute("go", "east");
        String output = harness.output();
        assertTrue(output.contains("you are teleported away!"));
        Room destination = harness.game.getPlayer().getCurrentRoom();
        assertNotSame(transport, destination);
        assertNotSame(office, destination);
        assertTrue(harness.game.getRooms().contains(destination));
        assertTrue(output.contains("You are " + destination.getShortDescription() + "."));
    }

    @Test
    public void teleportDestinationIsDeterministicForSameSeed() throws Exception {
        TestSupport.GameHarness first = new TestSupport.GameHarness(7L);
        TestSupport.GameHarness second = new TestSupport.GameHarness(7L);
        teleportFromOffice(first);
        teleportFromOffice(second);
        assertEquals(first.game.getPlayer().getCurrentRoom().getShortDescription(),
                second.game.getPlayer().getCurrentRoom().getShortDescription());
    }

    @Test
    public void teleportAlwaysLandsInAnotherRegularRoomForManySeeds() throws Exception {
        for (long seed = 0; seed < 20; seed++) {
            TestSupport.GameHarness harness = new TestSupport.GameHarness(seed);
            Room transport = findTransportRoom(harness.game);
            harness.execute("go", "south");
            harness.execute("go", "east");
            Room office = harness.game.getPlayer().getCurrentRoom();
            harness.execute("go", "east");

            Room destination = harness.game.getPlayer().getCurrentRoom();
            assertNotSame(transport, destination);
            assertNotSame(office, destination);
            assertFalse(destination.isTransport());
        }
    }

    @Test
    public void backAfterTeleportReturnsToRoomBeforeTransport() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness(3L);
        harness.execute("go", "south");
        harness.execute("go", "east");
        Room office = harness.game.getPlayer().getCurrentRoom();
        harness.execute("go", "east");
        harness.clearOutput();

        harness.execute("back");
        assertTrue(harness.output().contains("You are in the computing admin office."));
        assertSame(office, harness.game.getPlayer().getCurrentRoom());
    }

    @Test
    public void magicCookieNeverPlacedInTransportRoom() throws Exception {
        for (long seed = 0; seed < 20; seed++) {
            TestSupport.GameHarness harness = new TestSupport.GameHarness(seed);
            for (Room room : harness.game.getRooms()) {
                if (room.isTransport()) {
                    assertFalse(room.findItem("cookie") != null
                            && room.findItem("cookie").isMagicCookie());
                }
            }
        }
    }

    @Test
    public void transportRoomCanBeEnteredOnlyFromOffice() throws Exception {
        TestSupport.GameHarness harness = new TestSupport.GameHarness(5L);
        Room transport = findTransportRoom(harness.game);
        assertNotNull(transport);
        assertNotNull(findRoom(harness.game, "in the computing admin office").getExit("east"));
        assertSame(transport,
                findRoom(harness.game, "in the computing admin office").getExit("east"));
    }

    private void teleportFromOffice(TestSupport.GameHarness harness) throws Exception {
        harness.execute("go", "south");
        harness.execute("go", "east");
        harness.execute("go", "east");
    }

    private Room findTransportRoom(Game game) {
        for (Room room : game.getRooms()) {
            if (room.isTransport()) {
                return room;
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
