package de.inspectius.move.data.local

import android.net.http.HttpException
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresExtension
import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import de.inspectius.move.data.remote.ItemApi
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class ItemRemoteMediator(
    private val api: ItemApi,
    private val db: AppDatabase,
) : RemoteMediator<Int, ItemEntity>() {

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    override suspend fun load(loadType: LoadType, state: PagingState<Int, ItemEntity>): MediatorResult {

        val page = when (loadType) {
            LoadType.REFRESH -> 1
            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
            LoadType.APPEND -> {
                val keys = db.remoteKeysDao().get(KEY)
                    ?: return MediatorResult.Success(endOfPaginationReached = false)
                keys.nextPage ?: return MediatorResult.Success(endOfPaginationReached = true)
            }
        }
        val pageSize = state.config.pageSize

        Log.d("Paging", "LoadType: $loadType")
        Log.d("Paging", "PageSize: ${state.config.pageSize}")

        return try {
            val response = api.getPageItems(page, pageSize, "de")
            val end = page >= response.totalPages
            db.withTransaction {
                if (loadType == LoadType.REFRESH) db.itemDao().clearAll()
                val offset = (page - 1) * pageSize
                db.itemDao().upsertAll(
                    response.items.mapIndexed { i, dto ->
                        ItemEntity(dto.id, dto.title, dto.description, offset + i)
                    }
                )
                db.remoteKeysDao().upsert(RemoteKeys(KEY, if (end) null else page + 1))
            }
            MediatorResult.Success(endOfPaginationReached = end)
        } catch (e: IOException) {
            MediatorResult.Error(e)
        } catch (e: HttpException) {
            MediatorResult.Error(e)
        }
    }

    private companion object { const val KEY = "items" }
}