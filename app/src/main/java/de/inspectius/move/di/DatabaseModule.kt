package de.inspectius.move.di

import android.content.Context
import androidx.room.Room
import dagger.hilt.InstallIn
import dagger.Provides
import dagger.Module
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import de.inspectius.move.data.local.AppDatabase
import de.inspectius.move.data.local.ItemDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun db(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "app.db").build()

    @Provides
    fun itemDao(db: AppDatabase): ItemDao = db.itemDao()
}