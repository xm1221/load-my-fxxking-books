package cn.xm1221.lmfb

import org.slf4j.Logger
import org.slf4j.LoggerFactory

object LmfbMod {
    const val MOD_ID = "lmfb"
    val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)


    fun init() {
        LOGGER.info("Load My Fxxking Books initialized")
    }
}
