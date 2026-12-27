package com.pivomod.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.LinkedHashMap;
import java.util.Map;

/** Player's own titles and notes for entries of the brewer's book. */
public record BookNotes(Map<String, BookEntry> entries) {
    public static final BookNotes EMPTY = new BookNotes(Map.of());

    public static final Codec<BookEntry> ENTRY_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("title", "").forGetter(BookEntry::title),
            Codec.STRING.optionalFieldOf("notes", "").forGetter(BookEntry::notes)
    ).apply(instance, BookEntry::new));

    public static final Codec<BookNotes> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(Codec.STRING, ENTRY_CODEC).optionalFieldOf("entries", Map.of()).forGetter(BookNotes::entries)
    ).apply(instance, BookNotes::new));

    public String title(String id) {
        BookEntry entry = entries.get(id);
        return entry == null ? "" : entry.title();
    }

    public String notes(String id) {
        BookEntry entry = entries.get(id);
        return entry == null ? "" : entry.notes();
    }

    public BookNotes with(String id, String title, String notes) {
        Map<String, BookEntry> copy = new LinkedHashMap<>(entries);
        if (title.isEmpty() && notes.isEmpty()) {
            copy.remove(id);
        } else {
            copy.put(id, new BookEntry(title, notes));
        }
        return new BookNotes(copy);
    }

    public record BookEntry(String title, String notes) {
    }
}
