package top.maplex.ioctest.shop

import org.bukkit.entity.Player
import taboolib.expansion.ioc.annotation.Component
import taboolib.expansion.ioc.annotation.PostConstruct
import taboolib.expansion.ioc.scope.ioc
import top.maplex.ioctest.data.CurrencyData
import top.maplex.ioctest.manager.CurrencyManager

/**
 * 商店服务（全局单例）。
 *
 * 管理商品列表，处理购买逻辑。
 * 通过 Player.ioc<CurrencyManager> 获取玩家的货币管理器来扣款。
 */
@Component
class ShopService {

    private val items = mutableMapOf<String, ShopItem>()

    @PostConstruct
    fun init() {
        // 注册默认商品
        register(ShopItem("bread", "面包", 5, CurrencyManager.Type.DIAMOND, "恢复饥饿值"))
        register(ShopItem("sword", "铁剑", 20, CurrencyManager.Type.DIAMOND, "一把普通的铁剑"))
        register(ShopItem("bow", "弓", 15, CurrencyManager.Type.EMERALD, "远程武器"))
        register(ShopItem("arrow_x64", "箭矢x64", 8, CurrencyManager.Type.EMERALD, "64支箭"))
        register(ShopItem("lucky_box", "幸运宝箱", 100, CurrencyManager.Type.XIXI_COIN, "开出随机奖励"))
        register(ShopItem("pet_egg", "宠物蛋", 200, CurrencyManager.Type.XIXI_COIN, "孵化一只随机宠物"))
    }

    fun register(item: ShopItem) {
        items[item.id] = item
    }

    fun getItem(id: String): ShopItem? = items[id]

    fun listItems(): List<ShopItem> = items.values.toList()

    /**
     * 玩家购买商品
     * @return 购买结果描述
     */
    fun buy(player: Player, itemId: String): String {
        val item = items[itemId] ?: return "商品不存在: $itemId"
        val manager = player.ioc<CurrencyManager>() ?: return "数据未加载"
        if (!manager.has(item.currency, item.price)) {
            return "余额不足，需要 ${item.price} ${item.currency.display}，当前 ${manager.get(item.currency)}"
        }
        // 直接修改字段 + 选择性更新，只写入变动的那一列
        when (item.currency) {
            CurrencyManager.Type.DIAMOND -> {
                manager.data.diamond -= item.price
                manager.update(CurrencyData::diamond)
            }
            CurrencyManager.Type.EMERALD -> {
                manager.data.emerald -= item.price
                manager.update(CurrencyData::emerald)
            }
            CurrencyManager.Type.XIXI_COIN -> {
                manager.data.xixiCoin -= item.price
                manager.update(CurrencyData::xixiCoin)
            }
        }
        // 这里可以给玩家发放物品，demo 省略
        return "购买成功: ${item.name}，花费 ${item.price} ${item.currency.display}"
    }
}
