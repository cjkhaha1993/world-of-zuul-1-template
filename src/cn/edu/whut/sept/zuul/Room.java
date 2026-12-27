package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 房间类：表示游戏地图中的一个房间。
 *
 * <p>每个房间保存一段简短的文字描述，以及若干按方向命名的出口。
 * 房间之间通过方向建立连接，玩家使用 {@code go} 命令即可沿出口移动。
 * 房间还负责生成自身的完整描述，包括出口信息，从而避免主控类直接拼装房间细节。</p>
 */
public class Room
{
    /** 房间的简短描述，例如 "in a lecture theater". */
    private String description;

    /** 房间出口表：键为方向名称，值为对应的相邻房间. */
    private HashMap<String, Room> exits;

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
     * 获取房间的简短描述。
     *
     * @return 房间的简短描述文本
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取房间的完整描述，包含房间描述和所有出口方向。
     *
     * <p>输出格式形如：</p>
     * <pre>
     * You are in a lecture theater.
     * Exits: west
     * </pre>
     *
     * @return 包含房间描述与出口信息的完整描述字符串
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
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
