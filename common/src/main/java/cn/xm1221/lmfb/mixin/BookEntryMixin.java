package cn.xm1221.lmfb.mixin;

import cn.xm1221.lmfb.LmfbError;
import cn.xm1221.lmfb.LmfbErrorPageFactory;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.patchouli.client.book.BookContentsBuilder;
import vazkii.patchouli.client.book.BookEntry;
import vazkii.patchouli.client.book.BookPage;
import vazkii.patchouli.common.book.Book;

import java.util.List;

@Mixin(value = BookEntry.class, remap = false)
public class BookEntryMixin {

    @Shadow
    @Final
    private Book book;

    @Shadow
    @Final
    private ResourceLocation id;

    @Unique
    private BookPage lmfb$replacementPage;

    @WrapOperation(
        method = "build",
        at = @At(
            value = "INVOKE",
            target = "Lvazkii/patchouli/client/book/BookPage;build(Lnet/minecraft/world/level/Level;Lvazkii/patchouli/client/book/BookEntry;Lvazkii/patchouli/client/book/BookContentsBuilder;I)V"
        )
    )
    private void lmfb$buildPage(
        BookPage instance,
        Level level,
        BookEntry entry,
        BookContentsBuilder builder,
        int pageNum,
        Operation<Void> original
    ) {
        lmfb$replacementPage = null;
        try {
            original.call(instance, level, entry, builder, pageNum);
        } catch (Throwable t) {
            LmfbError.record(this.book.id, "page", this.id + "#" + pageNum, t);
            lmfb$replacementPage = LmfbErrorPageFactory.create(
                this.book,
                this.id,
                pageNum,
                t,
                level,
                entry,
                builder
            );
        }
    }

    @WrapOperation(
        method = "build",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/List;add(Ljava/lang/Object;)Z"
        )
    )
    private boolean lmfb$addPage(List<BookPage> instance, Object page, Operation<Boolean> original) {
        BookPage replacement = lmfb$replacementPage;
        lmfb$replacementPage = null;
        if (replacement != null) {
            return original.call(instance, replacement);
        }
        return original.call(instance, page);
    }
}
