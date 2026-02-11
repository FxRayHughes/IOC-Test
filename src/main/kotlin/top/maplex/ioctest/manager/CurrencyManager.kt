package top.maplex.ioctest.manager

import taboolib.expansion.ioc.annotation.Component
import taboolib.expansion.ioc.bean.BeanScope
import taboolib.expansion.ioc.scope.PlayerOperator
import top.maplex.ioctest.data.CurrencyData

/**
 * 玩家货币管理器。
 *
 * 每个在线玩家拥有独立的 CurrencyManager 实例，
 * 通过 [data] 直接访问该玩家的货币数据。
 */
@Component(scope = BeanScope.PLAYER)
class CurrencyManager : PlayerOperator<CurrencyData>() {

    /** 货币类型枚举 */
    enum class Type(val display: String) {
        DIAMOND("钻石"),
        EMERALD("绿宝石"),
        XIXI_COIN("嘻嘻币");

        companion object {
            fun fromName(name: String): Type? = entries.find {
                it.name.equals(name, true) || it.display == name
            }
        }
    }

    // ========== 查询 ==========

    fun get(type: Type): Int = when (type) {
        Type.DIAMOND -> data.diamond
        Type.EMERALD -> data.emerald
        Type.XIXI_COIN -> data.xixiCoin
    }

    // ========== 增减 ==========

    fun add(type: Type, amount: Int) {
        set(type, get(type) + amount)
    }

    fun take(type: Type, amount: Int): Boolean {
        if (get(type) < amount) return false
        set(type, get(type) - amount)
        return true
    }

    fun set(type: Type, value: Int) {
        when (type) {
            Type.DIAMOND -> {
                data.diamond = value
                update(CurrencyData::diamond)
            }
            Type.EMERALD -> {
                data.emerald = value
                update(CurrencyData::emerald)
            }
            Type.XIXI_COIN -> {
                data.xixiCoin = value
                update(CurrencyData::xixiCoin)
            }
        }
    }

    fun has(type: Type, amount: Int): Boolean = get(type) >= amount

    // ========== 排行榜 ==========

    fun topDiamond(limit: Int = 10) = top("diamond", limit)
    fun topEmerald(limit: Int = 10) = top("emerald", limit)
    fun topXixiCoin(limit: Int = 10) = top("xixiCoin", limit)

    // ========== 生命周期 ==========

    override fun onLoad() {
        // 玩家上线，数据已从数据库加载到 data 中
    }

    override fun onSave() {
        // 定时保存 / 退出前保存
    }

    override fun onQuit() {
        // 玩家退出后的清理逻辑
    }
}
