package cn.xm1221.lmfb.forge

import cn.xm1221.lmfb.LmfbMod
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.loading.FMLEnvironment

@Mod(LmfbMod.MOD_ID)
object LmfbForge {
    init {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            LmfbMod.init()
        }
    }
}
