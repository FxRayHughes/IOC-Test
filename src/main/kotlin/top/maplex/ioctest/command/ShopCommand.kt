package top.maplex.ioctest.command

import org.bukkit.entity.Player
import taboolib.common.platform.command.CommandBody
import taboolib.common.platform.command.CommandHeader
import taboolib.common.platform.command.int
import taboolib.common.platform.command.mainCommand
import taboolib.common.platform.command.subCommand
import taboolib.expansion.createHelper
import taboolib.expansion.ioc.bean.BeanContainer
import taboolib.expansion.ioc.scope.ioc
import top.maplex.ioctest.manager.CurrencyManager
import top.maplex.ioctest.shop.ShopService

@CommandHeader(name = "ioctest", aliases = ["it"], permission = "ioctest.use")
object ShopCommand {

    @CommandBody
    val main = mainCommand {
        createHelper()
    }

    /** 查看自己的货币余额 */
    @CommandBody
    val balance = subCommand {
        execute<Player> { sender, _, _ ->
            val mgr = sender.ioc<CurrencyManager>()
            if (mgr == null) {
                sender.sendMessage("§c数据未加载")
                return@execute
            }
            sender.sendMessage("§e=== 我的货币 ===")
            CurrencyManager.Type.entries.forEach {
                sender.sendMessage("§7${it.display}: §f${mgr.get(it)}")
            }
        }
    }

    /** 给自己添加货币（测试用） */
    @CommandBody(permission = "ioctest.admin")
    val give = subCommand {
        dynamic("货币类型") {
            suggestion<Player> { _, _ ->
                CurrencyManager.Type.entries.map { it.name.lowercase() }
            }
            int("数量") {
                execute<Player> { sender, context, _ ->
                    val type = CurrencyManager.Type.fromName(context["货币类型"])
                    if (type == null) {
                        sender.sendMessage("§c未知货币类型: ${context["货币类型"]}")
                        return@execute
                    }
                    val amount = context.int("数量")
                    val mgr = sender.ioc<CurrencyManager>() ?: return@execute
                    mgr.add(type, amount)
                    sender.sendMessage("§a已添加 $amount ${type.display}，当前: ${mgr.get(type)}")
                }
            }
        }
    }

    /** 查看商店列表 */
    @CommandBody
    val shop = subCommand {
        execute<Player> { sender, _, _ ->
            val service = BeanContainer.getBean(ShopService::class.java)
            if (service == null) {
                sender.sendMessage("§c商店服务未初始化")
                return@execute
            }
            sender.sendMessage("§e=== 商店 ===")
            service.listItems().forEach { item ->
                sender.sendMessage("§7[${item.id}] §f${item.name} §7- ${item.price} ${item.currency.display} §8${item.description}")
            }
        }
    }

    /** 购买商品 */
    @CommandBody
    val buy = subCommand {
        dynamic("商品ID") {
            suggestion<Player> { _, _ ->
                BeanContainer.getBean(ShopService::class.java)?.listItems()?.map { it.id } ?: emptyList()
            }
            execute<Player> { sender, context, _ ->
                val service = BeanContainer.getBean(ShopService::class.java) ?: return@execute
                val result = service.buy(sender, context["商品ID"])
                sender.sendMessage("§a$result")
            }
        }
    }

    /** 查看排行榜 */
    @CommandBody
    val top = subCommand {
        dynamic("货币类型") {
            suggestion<Player> { _, _ ->
                CurrencyManager.Type.entries.map { it.name.lowercase() }
            }
            execute<Player> { sender, context, _ ->
                val type = CurrencyManager.Type.fromName(context["货币类型"])
                if (type == null) {
                    sender.sendMessage("§c未知货币类型")
                    return@execute
                }
                val mgr = sender.ioc<CurrencyManager>() ?: return@execute
                val list = when (type) {
                    CurrencyManager.Type.DIAMOND -> mgr.topDiamond()
                    CurrencyManager.Type.EMERALD -> mgr.topEmerald()
                    CurrencyManager.Type.XIXI_COIN -> mgr.topXixiCoin()
                }
                sender.sendMessage("§e=== ${type.display}排行榜 ===")
                list.forEachIndexed { i, data ->
                    sender.sendMessage("§7#${i + 1} §f${data.uuid} §7- ${when (type) {
                        CurrencyManager.Type.DIAMOND -> data.diamond
                        CurrencyManager.Type.EMERALD -> data.emerald
                        CurrencyManager.Type.XIXI_COIN -> data.xixiCoin
                    }}")
                }
            }
        }
    }
}
