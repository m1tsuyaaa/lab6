package com.example.unscramble.data

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Репозиторий геолокации абстрагирует callback-источник и отдаёт холодный Flow.
 * Каждый новый коллектор заново подписывается на callback-источник.
 */
class LocationRepository(
    private val dataSource: LocationDataSource = LocationDataSource()
) {
    fun observeLocation(sourceName: String): Flow<Location> = callbackFlow {
        val subscription = dataSource.start(sourceName) { location ->
            trySend(location)
        }
        awaitClose { subscription.close() }
    }
}
