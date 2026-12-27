package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 玩家类：保存玩家的基本信息、当前位置、随身携带的物品以及负重上限。
 *
 * <p>把玩家状态从 {@link Game} 中独立出来，符合“责任驱动设计”原则：
 * 玩家位置、背包物品和负重限制都属于玩家自身的职责。该类提供拾取、丢弃、
 * 查询物品以及吃掉魔法饼干增加负重上限等操作。</p>
 */
public class Player
{
    /** 玩家默认的负重上限. */
    public static final int DEFAULT_MAX_WEIGHT = 10;

    /** 吃掉一个魔法饼干后负重上限的增加值. */
    public static final int MAGIC_COOKIE_BONUS = 10;

    /** 玩家姓名. */
    private final String name;

    /** 玩家当前所在的房间. */
    private Room currentRoom;

    /** 玩家随身携带的物品列表. */
    private final List<Item> inventory = new ArrayList<>();

    /** 玩家当前允许携带的最大总重量. */
    private int maxWeight;

    /**
     * 使用默认负重上限创建玩家。
     *
     * @param name 玩家姓名，不能为空
     * @param currentRoom 玩家初始所在房间，不能为 {@code null}
     * @throws IllegalArgumentException 当姓名或房间不合法时抛出
     */
    public Player(String name, Room currentRoom)
    {
        this(name, currentRoom, DEFAULT_MAX_WEIGHT);
    }

    /**
     * 创建玩家并指定负重上限。
     *
     * @param name 玩家姓名，不能为空
     * @param currentRoom 玩家初始所在房间，不能为 {@code null}
     * @param maxWeight 负重上限，不能为负数
     * @throws IllegalArgumentException 当参数不合法时抛出
     */
    public Player(String name, Room currentRoom, int maxWeight)
    {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("玩家姓名不能为空");
        }
        if (currentRoom == null) {
            throw new IllegalArgumentException("玩家所在房间不能为空");
        }
        if (maxWeight < 0) {
            throw new IllegalArgumentException("负重上限不能为负数");
        }
        this.name = name;
        this.currentRoom = currentRoom;
        this.maxWeight = maxWeight;
    }

    /**
     * 获取玩家姓名。
     *
     * @return 玩家姓名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取玩家当前所在房间。
     *
     * @return 当前房间对象
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 将玩家移动到指定房间。
     *
     * @param room 目标房间，不能为 {@code null}
     * @throws IllegalArgumentException 当目标房间为 {@code null} 时抛出
     */
    public void moveTo(Room room)
    {
        if (room == null) {
            throw new IllegalArgumentException("目标房间不能为空");
        }
        currentRoom = room;
    }

    /**
     * 获取玩家的负重上限。
     *
     * @return 当前最大可携带重量
     */
    public int getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * 增加玩家的负重上限。
     *
     * @param delta 增加量，必须为正数
     * @throws IllegalArgumentException 当增加量不为正数时抛出
     */
    public void increaseMaxWeight(int delta)
    {
        if (delta <= 0) {
            throw new IllegalArgumentException("负重上限增加量必须为正数");
        }
        maxWeight += delta;
    }

    /**
     * 获取玩家随身物品列表的副本。
     *
     * @return 物品列表副本；没有物品时返回空列表
     */
    public List<Item> getInventory()
    {
        return new ArrayList<>(inventory);
    }

    /**
     * 计算玩家当前携带物品的总重量。
     *
     * @return 随身物品重量之和
     */
    public int getTotalWeight()
    {
        int total = 0;
        for (Item item : inventory) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 判断玩家是否可以再携带指定物品（不超重）。
     *
     * @param item 待判断的物品
     * @return 若加入该物品后总重量不超过负重上限则返回 {@code true}，否则返回 {@code false}
     */
    public boolean canCarry(Item item)
    {
        if (item == null) {
            return false;
        }
        return getTotalWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 尝试拾取一件物品。
     *
     * <p>只有物品允许拾取且不会导致超重时才会加入背包并返回 {@code true}。</p>
     *
     * @param item 待拾取的物品
     * @return 拾取成功返回 {@code true}，否则返回 {@code false}
     */
    public boolean pickUp(Item item)
    {
        if (item == null || !item.canBePickedUp() || !canCarry(item)) {
            return false;
        }
        inventory.add(item);
        return true;
    }

    /**
     * 根据名称在背包中查找物品（名称比较不区分大小写）。
     *
     * @param name 物品名称
     * @return 找到的物品；若背包中没有该物品则返回 {@code null}
     */
    public Item findItem(String name)
    {
        if (name == null) {
            return null;
        }
        for (Item item : inventory) {
            if (item.getName().equalsIgnoreCase(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 判断玩家是否携带指定名称的物品。
     *
     * @param name 物品名称
     * @return 携带该物品返回 {@code true}，否则返回 {@code false}
     */
    public boolean hasItem(String name)
    {
        return findItem(name) != null;
    }

    /**
     * 从背包中移除指定名称的物品。
     *
     * @param name 物品名称
     * @return 被移除的物品；若背包中没有该物品则返回 {@code null}
     */
    public Item removeItem(String name)
    {
        Item item = findItem(name);
        if (item != null) {
            inventory.remove(item);
        }
        return item;
    }

    /**
     * 取出并清空背包中的所有物品。
     *
     * @return 包含原背包全部物品的列表
     */
    public List<Item> dropAll()
    {
        List<Item> dropped = new ArrayList<>(inventory);
        inventory.clear();
        return dropped;
    }

    /**
     * 吃掉背包中的魔法饼干。
     *
     * <p>若背包中存在魔法饼干，则将其移除并增加负重上限；否则返回 {@code false}。</p>
     *
     * @return 成功吃掉魔法饼干返回 {@code true}，否则返回 {@code false}
     */
    public boolean eatMagicCookie()
    {
        Iterator<Item> iterator = inventory.iterator();
        while (iterator.hasNext()) {
            Item item = iterator.next();
            if (item.isMagicCookie()) {
                iterator.remove();
                maxWeight += MAGIC_COOKIE_BONUS;
                return true;
            }
        }
        return false;
    }
}
