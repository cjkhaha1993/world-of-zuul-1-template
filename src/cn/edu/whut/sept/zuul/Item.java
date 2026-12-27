package cn.edu.whut.sept.zuul;

/**
 * 游戏中的物品。
 *
 * <p>每个物品拥有唯一的简短名称（用于命令参数，如 {@code take book}）、
 * 一段详细描述和一个非负的重量值。物品可以标记为是否可被拾取，
 * 也可以标记为魔法饼干（玩家吃掉后可增加负重上限）。</p>
 */
public class Item
{
    /** 物品的简短名称，用于在 take、drop 等命令中指定物品. */
    private final String name;

    /** 物品的详细描述，用于在房间或背包中展示. */
    private final String description;

    /** 物品的重量，必须为非负数. */
    private final int weight;

    /** 该物品是否允许玩家拾取. */
    private final boolean pickable;

    /** 该物品是否为魔法饼干. */
    private final boolean magicCookie;

    /**
     * 创建一个可拾取的普通物品。
     *
     * @param name 物品名称，不能为空
     * @param description 物品描述
     * @param weight 物品重量，不能为负数
     * @throws IllegalArgumentException 当名称为空或重量为负数时抛出
     */
    public Item(String name, String description, int weight)
    {
        this(name, description, weight, true, false);
    }

    /**
     * 创建一个可指定是否可拾取的普通物品。
     *
     * @param name 物品名称，不能为空
     * @param description 物品描述
     * @param weight 物品重量，不能为负数
     * @param pickable 是否允许玩家拾取
     * @throws IllegalArgumentException 当名称为空或重量为负数时抛出
     */
    public Item(String name, String description, int weight, boolean pickable)
    {
        this(name, description, weight, pickable, false);
    }

    /**
     * 创建一个完整属性的物品。
     *
     * @param name 物品名称，不能为空
     * @param description 物品描述
     * @param weight 物品重量，不能为负数
     * @param pickable 是否允许玩家拾取
     * @param magicCookie 是否为魔法饼干
     * @throws IllegalArgumentException 当名称为空或重量为负数时抛出
     */
    public Item(String name, String description, int weight, boolean pickable, boolean magicCookie)
    {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("物品名称不能为空");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("物品重量不能为负数");
        }
        this.name = name;
        this.description = description == null ? "" : description;
        this.weight = weight;
        this.pickable = pickable;
        this.magicCookie = magicCookie;
    }

    /**
     * 获取物品名称。
     *
     * @return 物品的简短名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取物品描述。
     *
     * @return 物品的详细描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 获取物品重量。
     *
     * @return 物品重量
     */
    public int getWeight()
    {
        return weight;
    }

    /**
     * 判断该物品是否允许被玩家拾取。
     *
     * @return 可拾取返回 {@code true}，不可拾取返回 {@code false}
     */
    public boolean canBePickedUp()
    {
        return pickable;
    }

    /**
     * 判断该物品是否为魔法饼干。
     *
     * @return 是魔法饼干返回 {@code true}，否则返回 {@code false}
     */
    public boolean isMagicCookie()
    {
        return magicCookie;
    }

    /**
     * 生成物品的详细信息文本，包含名称、描述和重量。
     *
     * @return 形如 {@code "book: an old book (weight: 3)"} 的文本
     */
    public String getDetail()
    {
        return name + ": " + description + " (weight: " + weight + ")";
    }
}
