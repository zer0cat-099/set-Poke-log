package com.example.setpokelog.data

class BerryRepository(private val dataSource: BerryDataSource) {
    suspend fun getCandidates(): List<BerryCandidate> = (1..3).map { id ->
        val berry = dataSource.getBerry(id)
        val item = dataSource.getItem(berry.item.name)
        val name = item.names.firstOrNull { it.language.name == "ko" }?.name
            ?: berry.item.name
        val description = item.descriptions.lastOrNull { it.language.name == "ko" }
            ?: item.descriptions.last { it.language.name == "en" }
        BerryCandidate(
            berry.id, name, description.text.replace('\n', ' '), item.sprites.imageUrl
        )
    }
}
