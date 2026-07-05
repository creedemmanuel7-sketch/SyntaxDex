package studio.credson.syntaxdex.data.local.db

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import studio.credson.syntaxdex.data.local.dao.CreatureDao
import studio.credson.syntaxdex.data.local.entity.CreatureEntity
import javax.inject.Inject

class DatabaseSeeder @Inject constructor(
    private val creatureDao: CreatureDao
) {
    suspend fun seedIfNeeded(context: Context) {
        Log.d("SEEDER", "seedIfNeeded() appelé")
        val existing = creatureDao.getCountSync()
        Log.d("SEEDER", "Count actuel : $existing")
        if (existing > 0) {
            Log.d("SEEDER", "Base déjà peuplée, skip")
            return // déjà seedé, on ne refait pas
        }

        val files = listOf(
            "creatures_netzone.json",
            "creatures_aisector.json",
            "creatures_devcore.json",
            "creatures_cloudvault.json"
        )

        val gson = Gson()
        val type = object : TypeToken<List<CreatureEntity>>() {}.type

        files.forEach { fileName ->
            Log.d("SEEDER", "Insertion monde : $fileName")
            val json = context.assets.open(fileName)
                .bufferedReader()
                .use { it.readText() }
            val creatures: List<CreatureEntity> = gson.fromJson(json, type)
            creatureDao.insertAll(creatures)
            Log.d("SEEDER", "Insertion terminée : $fileName")
        }
        Log.d("SEEDER", "Seeding complet !")
    }
}
