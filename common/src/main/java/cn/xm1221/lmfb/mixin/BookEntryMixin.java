package cn.xm1221.lmfb.mixin;

import cn.xm1221.lmfb.LmfbError;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.patchouli.client.book.BookContentsBuilder;
import vazkii.patchouli.client.book.BookEntry;
import vazkii.patchouli.client.book.BookPage;
import vazkii.patchouli.common.book.Book;

import java.util.List;

@Mixin(value = BookEntry.class,remap = false)
public class BookEntryMixin {

    @Shadow
    @Final
    private Book book;

    @Shadow
    @Final
    private ResourceLocation id;

    @WrapOperation(method = "build",at = @At(value = "INVOKE", target = "Lvazkii/patchouli/client/book/BookPage;build(Lnet/minecraft/world/level/Level;Lvazkii/patchouli/client/book/BookEntry;Lvazkii/patchouli/client/book/BookContentsBuilder;I)V"))
    private void lfmb$build(BookPage instance, Level level, BookEntry entry, BookContentsBuilder builder, int pageNum, Operation<Void> original){
        try {
            original.call(instance, level, entry, builder, pageNum);
        } catch (Exception e) {
            LmfbError.record(this.book.id,"page",this.id.toString()+": "+pageNum,e);
        }
    }

    @WrapOperation(method = "build",at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private boolean lfmb$page(List instance, Object e, Operation<Boolean> original){
        try {
            return original.call(instance, e);
        } catch (Exception exception){
            LmfbError.record(this.book.id,"page",this.id.toString(),exception);
        }
    }
}
