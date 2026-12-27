package cn.xm1221.lmfb.mixin;

import cn.xm1221.lmfb.LmfbError;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.patchouli.client.book.BookCategory;
import vazkii.patchouli.client.book.BookContentLoader;
import vazkii.patchouli.client.book.BookContentsBuilder;
import vazkii.patchouli.client.book.BookEntry;
import vazkii.patchouli.common.book.Book;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Mixin(value = BookContentsBuilder.class,remap = false)
public class BookContentsBuilderMixin {
    @Shadow()
    @Final
    private Book book;

    @Shadow
    @Final
    private Map<ResourceLocation, BookCategory> categories;

    @Inject(method = "loadFiles",at = @At("HEAD"))
    private void loadBookContents(CallbackInfo ci){
        LmfbError.clear(this.book.id);
    }

    @WrapOperation(method = "load",at = @At(value = "INVOKE", target = "Lvazkii/patchouli/client/book/BookContentsBuilder$LoadFunc;load(Lvazkii/patchouli/common/book/Book;Lvazkii/patchouli/client/book/BookContentLoader;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/resources/ResourceLocation;)Ljava/lang/Object;"))
   private Object lmfb$load(@Coerce Object instance, Book book, BookContentLoader bookContentLoader, ResourceLocation id1, ResourceLocation id2, Operation<Object> original){
        try {
            return original.call(instance, book, bookContentLoader, id1, id2);
        }
        catch (Exception e) {
            LmfbError.record(book.id,"load",id1+"&"+id2,e);
            return null;
        }
    }

    @WrapOperation(method = "build",at = @At(value = "INVOKE", target = "Ljava/util/Map;forEach(Ljava/util/function/BiConsumer;)V"))
    private void lmfb$buildC(Map instance, BiConsumer<? super Object, ? super Object> v, Operation<Void> original){
        ArrayList<ResourceLocation> failed = new ArrayList<>();
        original.call(instance, (BiConsumer<ResourceLocation,BookCategory>)(resourceLocation,bookCategory)->{
            try {
                v.accept(resourceLocation,bookCategory);
            }
            catch (Exception e) {
                LmfbError.record(book.id,"category",resourceLocation.toString(),e);
                failed.add(resourceLocation);
            }
        });
        failed.forEach(instance::remove);
    }

    @WrapOperation(method = "build",at = @At(value = "INVOKE", target = "Ljava/util/Collection;forEach(Ljava/util/function/Consumer;)V"))
    private void lmfb$buildE(Collection instance, Consumer consumer, Operation<Void> original){
        ArrayList<BookEntry> failed = new ArrayList<>();
        original.call(instance, (Consumer<BookEntry>)e->{
            try {
                consumer.accept(e);
            }
            catch (Exception ex) {
                LmfbError.record(book.id,"entry",e.getId().toString(),ex);
                failed.add(e);
            }
        });
        for (BookEntry bad : failed) {
            instance.remove(bad);
            if (bad.getCategory() != null) {
                bad.getCategory().getEntries().remove(bad);
            }
        }
    }




}
