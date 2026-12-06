package com.Thelnfamous1.craft_of_the_wild.item;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.JukeboxSong;

/** A music disc. Since 1.21 any item can play in a jukebox; the song itself lives in the jukebox_song registry. */
public class COTWRecordItem extends Item {

    private final ResourceKey<JukeboxSong> song;
    private final String author;

    public COTWRecordItem(ResourceKey<JukeboxSong> song, Properties properties, String author) {
        super(properties.jukeboxPlayable(song));
        this.song = song;
        this.author = author;
    }

    public ResourceKey<JukeboxSong> getSong() {
        return this.song;
    }

    public String getAuthor() {
        return this.author;
    }
}
