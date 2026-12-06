package com.Thelnfamous1.craft_of_the_wild.init;

import com.Thelnfamous1.craft_of_the_wild.COTWCommon;
import com.Thelnfamous1.craft_of_the_wild.registration.RegistryObject;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.JukeboxSong;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Jukebox songs are a datapack registry, so each music disc's song is generated as data from {@link #bootstrap}.
 * A song's description reuses its disc's {@code .desc} lang key.
 */
public class JukeboxSongInit {
    private static final List<Song> SONGS = new ArrayList<>();

    public record Song(ResourceKey<JukeboxSong> key, RegistryObject<SoundEvent> sound, String descriptionKey,
                       int lengthInSeconds, int comparatorOutput) {
    }

    /** Creates the song for the music disc with the given item id, such as "music_disc_stables". */
    public static ResourceKey<JukeboxSong> createSong(String discId, RegistryObject<SoundEvent> sound, int lengthInSeconds, int comparatorOutput) {
        String name = discId.startsWith("music_disc_") ? discId.substring("music_disc_".length()) : discId;
        ResourceKey<JukeboxSong> key = ResourceKey.create(Registries.JUKEBOX_SONG, COTWCommon.getResourceLocation(name));
        String descriptionKey = "item." + key.location().getNamespace() + "." + discId + ".desc";
        SONGS.add(new Song(key, sound, descriptionKey, lengthInSeconds, comparatorOutput));
        return key;
    }

    public static List<Song> getSongs() {
        return Collections.unmodifiableList(SONGS);
    }

    public static void bootstrap(BootstrapContext<JukeboxSong> context) {
        for (Song song : SONGS) {
            context.register(song.key(), new JukeboxSong(song.sound().asHolder(), Component.translatable(song.descriptionKey()),
                    song.lengthInSeconds(), song.comparatorOutput()));
        }
    }
}
