package com.example.setpokelog

import com.example.setpokelog.data.Root
import com.example.setpokelog.data.Species
import com.example.setpokelog.data.matchCandidates
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PokemonMatchTest {
    private val gson = Gson()

    @Test
    fun rerollExcludesOnlyThePreviousPokemon() {
        val all = (1..1025).toList()
        assertEquals(all, matchCandidates(null))
        for (previous in listOf(1, 525, 1025)) {
            assertEquals(all - previous, matchCandidates(previous))
        }
    }

    @Test
    fun readsArtworkAndSprite() {
        val pokemon = gson.fromJson("""
            {"id":1,"name":"bulbasaur",
             "sprites":{"front_default":"sprite","other":{"official-artwork":{"front_default":"art"}}}}
        """, Root::class.java)
        assertEquals("art", pokemon.sprites.other?.artwork?.url)
        assertEquals("sprite", pokemon.sprites.imageUrl)
    }

    @Test
    fun allowsMissingArtwork() {
        val pokemon = gson.fromJson("""
            {"id":1024,"name":"terapagos","sprites":{"front_default":"sprite"}}
        """, Root::class.java)
        assertNull(pokemon.sprites.other)
    }

    @Test
    fun selectsKoreanNameOnlyWhenAvailable() {
        val species = gson.fromJson("""
            {"names":[{"language":{"name":"en"},"name":"Bulbasaur"},
                      {"language":{"name":"ko"},"name":"이상해씨"}]}
        """, Species::class.java)
        assertEquals("이상해씨", species.koreanName())
        assertNull(Species(species.names.take(1)).koreanName())
    }
}
