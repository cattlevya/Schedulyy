package com.pemmob.schedulyy.di

import android.content.Context
import androidx.room.Room
import com.pemmob.schedulyy.data.local.SchedulyyDatabase
import com.pemmob.schedulyy.data.local.dao.ClassSessionDao
import com.pemmob.schedulyy.data.local.dao.CourseDao
import com.pemmob.schedulyy.data.local.dao.DivisionDao
import com.pemmob.schedulyy.data.local.dao.EventDao
import com.pemmob.schedulyy.data.local.dao.ProkerDao
import com.pemmob.schedulyy.data.local.dao.ReminderDao
import com.pemmob.schedulyy.data.local.dao.SemesterDao
import com.pemmob.schedulyy.data.local.dao.SpaceDao
import com.pemmob.schedulyy.data.local.dao.SubTaskDao
import com.pemmob.schedulyy.data.local.dao.TaskDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): SchedulyyDatabase {
        return Room.databaseBuilder(
            context,
            SchedulyyDatabase::class.java,
            SchedulyyDatabase.DATABASE_NAME
        ).build()
    }

    /**
     * Provider DAO (Data Access Object):
     * Method-method berikut menyuntikkan masing-masing DAO dari instance SchedulyyDatabase.
     * Setiap Repository yang membutuhkan akses tabel cukup meminta DAO ini via constructor injection
     * tanpa perlu tahu cara menginstansiasi database.
     */

    // Menyediakan DAO untuk tabel Spaces (ruang kerja/kategori)
    @Provides
    fun provideSpaceDao(db: SchedulyyDatabase): SpaceDao = db.spaceDao()

    // Menyediakan DAO untuk tabel Semester
    @Provides
    fun provideSemesterDao(db: SchedulyyDatabase): SemesterDao = db.semesterDao()

    // Menyediakan DAO untuk tabel Mata Kuliah (Courses)
    @Provides
    fun provideCourseDao(db: SchedulyyDatabase): CourseDao = db.courseDao()

    // Menyediakan DAO untuk tabel Sesi Jadwal Kuliah (Class Sessions)
    @Provides
    fun provideClassSessionDao(db: SchedulyyDatabase): ClassSessionDao = db.classSessionDao()

    // Menyediakan DAO untuk tabel Divisi Organisasi
    @Provides
    fun provideDivisionDao(db: SchedulyyDatabase): DivisionDao = db.divisionDao()

    // Menyediakan DAO untuk tabel Program Kerja (Proker)
    @Provides
    fun provideProkerDao(db: SchedulyyDatabase): ProkerDao = db.prokerDao()

    // Menyediakan DAO untuk tabel Kegiatan/Acara (Events)
    @Provides
    fun provideEventDao(db: SchedulyyDatabase): EventDao = db.eventDao()

    // Menyediakan DAO untuk tabel Tugas (Tasks)
    @Provides
    fun provideTaskDao(db: SchedulyyDatabase): TaskDao = db.taskDao()

    // Menyediakan DAO untuk tabel Sub-tugas (Checklist)
    @Provides
    fun provideSubTaskDao(db: SchedulyyDatabase): SubTaskDao = db.subTaskDao()

    // Menyediakan DAO untuk tabel Pengingat/Alarm (Reminders)
    @Provides
    fun provideReminderDao(db: SchedulyyDatabase): ReminderDao = db.reminderDao()
}

