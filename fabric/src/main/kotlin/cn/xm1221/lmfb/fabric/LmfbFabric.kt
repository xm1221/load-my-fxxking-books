package cn.xm1221.lmfb.fabric

import cn.xm1221.lmfb.LmfbMod
import net.fabricmc.api.ClientModInitializer

object LmfbFabric : ClientModInitializer {
    override fun onInitializeClient() {
        LmfbMod.init()
    }
}
