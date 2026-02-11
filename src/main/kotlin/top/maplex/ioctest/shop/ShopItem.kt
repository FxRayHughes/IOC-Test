package top.maplex.ioctest.shop

import top.maplex.ioctest.manager.CurrencyManager

/**
 * 商品定义
 */
data class ShopItem(
    val id: String,
    val name: String,
    val price: Int,
    val currency: CurrencyManager.Type,
    val description: String = ""
)
