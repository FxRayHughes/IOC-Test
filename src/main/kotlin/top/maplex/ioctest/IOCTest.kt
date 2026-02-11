package top.maplex.ioctest

import taboolib.common.platform.Plugin
import taboolib.common.platform.function.info
import taboolib.module.configuration.Config
import taboolib.module.configuration.ConfigFile

object IOCTest : Plugin() {

    @Config("config.yml")
    lateinit var config: ConfigFile

    override fun onEnable() {
        info("Successfully running IOC-Test!")
    }
}
