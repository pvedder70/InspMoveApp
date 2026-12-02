package de.inspectius.move.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import de.inspectius.move.data.local.AppDatabase
import de.inspectius.move.data.local.ItemEntity
import de.inspectius.move.data.local.ItemRemoteMediator
import de.inspectius.move.data.remote.ItemApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

/**
 * UI-Modell, falls ein Screen (z. B. ItemDetailScreen) mit `Item` statt `ItemEntity` arbeitet.
 * Falls es `Item` bei dir schon gibt: diese Klasse löschen und nur den Mapper anpassen.
 */
data class Item(val id: Long, val title: String, val description: String)

fun ItemEntity.toItem() = Item(id = id, title = title, description = description)

@Singleton
class ItemRepository @Inject constructor(
    private val api: ItemApi,
    private val db: AppDatabase,
) {
    // Paging-3-Pipeline: Room ist die Quelle, der RemoteMediator holt Seiten vom Server.
    @OptIn(ExperimentalPagingApi::class)
    fun items(): Flow<PagingData<ItemEntity>> = Pager(
        config = PagingConfig(pageSize = PAGE_SIZE, initialLoadSize = INITIAL_LOAD_SIZE, prefetchDistance = PREFETCH_DISTANCE, enablePlaceholders = false),
        remoteMediator = ItemRemoteMediator(api, db),
        pagingSourceFactory = { db.itemDao().pagingSource() },
    ).flow

    fun observeItems(): Flow<List<ItemEntity>> = db.itemDao().observeAll()
    fun observeItem(id: Long): Flow<ItemEntity?> = db.itemDao().observe(id)

    suspend fun refreshItem(id: Long): Result<Unit> = suspendRunCatching {
        val dto = api.getItem(id, "de")
        // sortIndex bleibt beim Update der Liste erhalten
        val existing = db.itemDao().observe(id).first()
        db.itemDao().upsert(
            ItemEntity(dto.id, dto.title, dto.description, existing?.sortIndex ?: Int.MAX_VALUE)
        )
    }

    companion object {
        const val PAGE_SIZE = 10
        const val INITIAL_LOAD_SIZE = 10
        const val PREFETCH_DISTANCE = 5
    }
}

suspend inline fun <T> suspendRunCatching(block: () -> T): Result<T> =
    try { Result.success(block()) }
    catch (e: CancellationException) { throw e }
    catch (e: Exception) { Result.failure(e) }

fun Throwable.toUserMessage(): String = when (this) {
    is IOException -> "Keine Verbindung zum Server"
    is HttpException -> when (code()) {
        401 -> "Anmeldung fehlgeschlagen oder Sitzung abgelaufen"
        404 -> "Nicht gefunden"
        else -> "Serverfehler (${code()})"
    }
    else -> "Unbekannter Fehler"
}