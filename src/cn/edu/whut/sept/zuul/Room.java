package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

/**
 * 房间类：表示游戏地图中的一个房间。
 *
 * <p>每个房间保存一段简短的文字描述、若干按方向命名的出口，以及任意数量的物品。
 * 房间之间通过方向建立连接，玩家使用 {@code go} 命令即可沿出口移动。
 * 房间还可以被标记为“传送房间”：玩家进入该类房间后会被随机传送到另一个房间。
 * 房间负责生成自身的完整描述，包括出口和物品信息，从而避免主控类直接拼装房间细节。</p>
 */
public class Room
{
    /** 房间的简短描述，例如 "in a lecture theater". */
    private String description;

    /** 房间出口表：键为方向名称，值为对应的相邻房间. */
    private HashMap<String, Room> exits;

    /** 房间内存放的物品列表，允许存放任意数量的物品. */
    private final List<Item> items = new ArrayList<>();

    /** 该房间是否为传送房间：玩家进入后会被随机传送到另一个房间. */
    private boolean transport;

    /**
     * 创建房间对象。
     *
     * @param description 房间的简短描述文本
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 为房间设置一个指定方向的出口。
     *
     * @param direction 出口方向，例如 {@code "north"}、{@code "east"}
     * @param neighbor 该方向连接的相邻房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 设置该房间是否为传送房间。
     *
     * @param transport {@code true} 表示玩家进入后会被随机传送，{@code false} 表示普通房间
     */
    public void setTransport(boolean transport)
    {
        this.transport = transport;
    }

    /**
     * 判断该房间是否为传送房间。
     *
     * @return 是传送房间返回 {@code true}，否则返回 {@code false}
     */
    public boolean isTransport()
    {
        return transport;
    }

    /**
     * 向房间内添加一件物品。
     *
     * @param item 待添加的物品；若为 {@code null} 则忽略
     */
    public void addItem(Item item)
    {
        if (item != null) {
            items.add(item);
        }
    }

    /**
     * 根据物品名称在房间内查找物品（名称比较不区分大小写）。
     *
     * @param name 物品名称
     * @return 找到的物品；若房间内不存在同名物品则返回 {@code null}
     */
    public Item findItem(String name)
    {
        if (name == null) {
            return null;
        }
        for (Item item : items) {
            if (item.getName().equalsIgnoreCase(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 从房间内移除指定名称的物品（名称比较不区分大小写）。
     *
     * @param name 物品名称
     * @return 被移除的物品；若房间内不存在该物品则返回 {@code null}
     */
    public Item removeItem(String name)
    {
        Item item = findItem(name);
        if (item != null) {
            items.remove(item);
        }
        return item;
    }

    /**
     * 获取房间内当前所有物品的列表副本。
     *
     * @return 物品列表；没有物品时返回空列表
     */
    public List<Item> getItems()
    {
        return new ArrayList<>(items);
    }

    /**
     * 计算房间内所有物品的总重量。
     *
     * @return 房间内物品重量之和
     */
    public int getTotalWeight()
    {
        int total = 0;
        for (Item item : items) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 获取房间的简短描述。
     *
     * @return 房间的简短描述文本
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取房间的完整描述，包含房间描述、出口方向和物品列表。
     *
     * <p>输出格式形如：</p>
     * <pre>
     * You are in a lecture theater.
     * Exits: west
     * Items: none
     * </pre>
     *
     * @return 包含房间描述、出口信息与物品信息的完整描述字符串
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString() + "\n" + getItemString();
    }

    /**
     * 生成出口信息字符串。
     *
     * @return 以 {@code "Exits:"} 开头、后接所有出口方向的字符串
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        // 遍历出口表的所有方向键；HashMap 的遍历顺序不保证固定
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 生成房间内物品的信息字符串。
     *
     * @return 房间内没有物品时返回 {@code "Items: none"}，否则逐行列出每件物品的
     *         名称、描述与重量
     */
    public String getItemString()
    {
        if (items.isEmpty()) {
            return "Items: none";
        }
        StringBuilder builder = new StringBuilder("Items:");
        for (Item item : items) {
            builder.append("\n  - ").append(item.getDetail());
        }
        return builder.toString();
    }

    /**
     * 根据方向获取相邻房间。
     *
     * @param direction 出口方向
     * @return 该方向连接的房间；若不存在该方向的出口则返回 {@code null}
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}
