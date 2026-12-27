package cn.xm1221.lmfb

import net.minecraft.resources.ResourceLocation

data class LmfbError(val book: ResourceLocation,val stage: String,val cause: String,val reason: Throwable) {

   // val collection:MutableMap<ResourceLocation, MutableList<LmfbError>> = mutableMapOf()

    fun call(){
        LmfbMod.LOGGER.info("Error Loading a Book $book because: $stage/$cause, reason: $reason")
    }

    companion object {
        val collection:MutableMap<ResourceLocation, MutableList<LmfbError>> = mutableMapOf()

        @JvmStatic
        fun clearALL(){
            collection.clear()
        }

        @JvmStatic
        fun record(book: ResourceLocation, stage: String, cause: String, reason: Throwable) {
            val list = collection.getOrPut(book, {mutableListOf()})
            val error = LmfbError(book, stage, cause, reason)
            error.call()
            list.add(error)
        }

        @JvmStatic
        fun read(book: ResourceLocation): List<LmfbError> {
            return collection[book]?.toList().orEmpty()
        }

        @JvmStatic
        fun clear(book:ResourceLocation){
            collection.remove(book)
        }
    }


}



