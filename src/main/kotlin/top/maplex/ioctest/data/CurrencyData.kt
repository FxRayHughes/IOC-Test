package top.maplex.ioctest.data

import taboolib.expansion.ioc.annotation.Component
import taboolib.expansion.ioc.bean.BeanScope
import taboolib.expansion.ioc.scope.PlayerData

/**
 * 玩家货币数据，自动持久化到数据库。
 * 继承 PlayerData 后 uuid 字段由框架自动管理。
 */
@Component(scope = BeanScope.PLAYER)
class CurrencyData : PlayerData() {

    /** 钻石 */
    var diamond: Int = 0

    /** 绿宝石 */
    var emerald: Int = 0

    /** 嘻嘻币 */
    var xixiCoin: Int = 0
}
