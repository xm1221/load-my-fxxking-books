package cn.xm1221.lmfb

import net.minecraft.resources.ResourceLocation

object LmfbErrorCollector {
    

    data class LmfbError(val book: ResourceLocation,val stage: String,val cause: String,val reason: Throwable) {

        fun call(){
            LmfbMod.LOGGER.info("Error Loading a Book $book because: $stage/$cause, reason: $reason")
        }

    }
}

