package studio.credson.syntaxdex

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import studio.credson.syntaxdex.data.local.db.DatabaseSeeder
import javax.inject.Inject

@HiltAndroidApp
class SyntaxDexApp : Application() {

    @Inject lateinit var seeder: DatabaseSeeder

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // Seed la base en arrière-plan au premier lancement
        appScope.launch {
            Log.d("APP", "Lancement du seeder")
            seeder.seedIfNeeded(applicationContext)
            Log.d("APP", "Seeder terminé")
        }
    }
}
