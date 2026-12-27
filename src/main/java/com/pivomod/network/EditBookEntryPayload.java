package com.pivomod.network;

import com.pivomod.Pivomod;
import com.pivomod.book.BookEntries;
import com.pivomod.component.BookNotes;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** C2S: the player saved their own title and notes for a book entry. */
public record EditBookEntryPayload(String entryId, String title, String notes) implements CustomPacketPayload {
    public static final Type<EditBookEntryPayload> TYPE = new Type<>(Pivomod.id("edit_book_entry"));

    public static final StreamCodec<RegistryFriendlyByteBuf, EditBookEntryPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(48), EditBookEntryPayload::entryId,
            ByteBufCodecs.stringUtf8(BookEntries.MAX_TITLE), EditBookEntryPayload::title,
            ByteBufCodecs.stringUtf8(BookEntries.MAX_NOTES), EditBookEntryPayload::notes,
            EditBookEntryPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(EditBookEntryPayload payload, net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.Context context) {
        ServerPlayer player = context.player();
        if (!BookEntries.isValid(payload.entryId())) {
            return;
        }
        ItemStack book = findBook(player);
        if (book.isEmpty()) {
            return;
        }
        String title = payload.title() == null ? "" : payload.title().trim();
        String notes = payload.notes() == null ? "" : payload.notes().strip();
        if (title.length() > BookEntries.MAX_TITLE) {
            title = title.substring(0, BookEntries.MAX_TITLE);
        }
        if (notes.length() > BookEntries.MAX_NOTES) {
            notes = notes.substring(0, BookEntries.MAX_NOTES);
        }
        BookNotes current = book.getOrDefault(ModComponents.BOOK_NOTES, BookNotes.EMPTY);
        book.set(ModComponents.BOOK_NOTES, current.with(payload.entryId(), title, notes));
        player.inventoryMenu.broadcastChanges();
        player.containerMenu.broadcastChanges();
    }

    public static ItemStack findBook(Player player) {
        if (player.getMainHandItem().is(ModItems.BREWERS_BOOK)) {
            return player.getMainHandItem();
        }
        if (player.getOffhandItem().is(ModItems.BREWERS_BOOK)) {
            return player.getOffhandItem();
        }
        return ItemStack.EMPTY;
    }
}
