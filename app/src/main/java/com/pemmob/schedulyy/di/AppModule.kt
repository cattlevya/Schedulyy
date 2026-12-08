package com.pemmob.schedulyy.di

import com.pemmob.schedulyy.data.local.dao.SpaceDao
import com.pemmob.schedulyy.data.local.entity.SpaceEntity
import com.pemmob.schedulyy.domain.model.SpaceType
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Qualifier
import javax.inject.Singleton

/**
 * Anotasi Kustom @ApplicationScope:
 * - @Qualifier: Anotasi Dagger yang digunakan untuk membedakan (disambiguasi) dependensi dengan tipe yang sama.
 *   Misalnya aplikasi memiliki banyak jenis CoroutineScope, qualifier ini menandai bahwa scope ini khusus level aplikasi.
 * - @Retention(AnnotationRetention.BINARY): Menyimpan anotasi ini dalam bytecode biner agar terbaca oleh compiler Hilt.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @ApplicationScope
    @Singleton
    @Provides
    fun provideApplicationScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Singleton
    @Provides
    fun provideSpaceSeeder(
        spaceDao: SpaceDao,
        @ApplicationScope scope: CoroutineScope
    ): SpaceSeeder = SpaceSeeder(spaceDao, scope).also { it.seed() }
}

class SpaceSeeder(
    private val spaceDao: SpaceDao,
    private val scope: CoroutineScope
) {
    fun seed() {
        scope.launch {
            // Mengecek apakah space ID 1 sudah ada
            val existing = spaceDao.getSpaceById(1L)
            // Jika belum ada (database baru/bersih), lakukan seeding
            if (existing == null) {
                spaceDao.insertAll(
                    listOf(
                        // Ruang kerja default 1: Pribadi
                        SpaceEntity(
                            id = 1L,
                            type = SpaceType.PRIBADI,
                            name = "Pribadi",
                            colorKey = "pastelButter",
                            iconKey = "person"
                        ),
                        // Ruang kerja default 2: Kuliah
                        SpaceEntity(
                            id = 2L,
                            type = SpaceType.KULIAH,
                            name = "Kuliah",
                            colorKey = "pastelSky",
                            iconKey = "school"
                        )
                    )
                )
            }
        }
    }
}

