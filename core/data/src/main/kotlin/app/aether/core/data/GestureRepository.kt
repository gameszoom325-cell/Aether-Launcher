package app.aether.core.data

import app.aether.core.database.GestureBindingDao
import app.aether.core.model.GestureActionType
import app.aether.core.model.GestureBinding
import app.aether.core.model.GestureTrigger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GestureRepository @Inject constructor(
    private val gestureDao: GestureBindingDao,
) {
    val bindings: Flow<List<GestureBinding>> = gestureDao.observeAll().map { rows ->
        if (rows.isEmpty()) defaultBindings() else rows.mapNotNull { it.toModel() }
    }

    suspend fun updateBinding(binding: GestureBinding) = withContext(Dispatchers.IO) {
        gestureDao.upsertAll(listOf(binding.toEntity()))
    }

    suspend fun resetToDefaults() = withContext(Dispatchers.IO) {
        gestureDao.clearAll()
        gestureDao.upsertAll(defaultBindings().map { it.toEntity() })
    }

    companion object {
        fun defaultBindings(): List<GestureBinding> = listOf(
            GestureBinding(GestureTrigger.SWIPE_UP, GestureActionType.OPEN_APP_DRAWER),
            GestureBinding(GestureTrigger.SWIPE_DOWN, GestureActionType.EXPAND_NOTIFICATIONS),
            GestureBinding(GestureTrigger.DOUBLE_TAP, GestureActionType.LOCK_SCREEN),
            GestureBinding(GestureTrigger.SWIPE_RIGHT, GestureActionType.OPEN_SEARCH),
            GestureBinding(GestureTrigger.PINCH_IN, GestureActionType.OPEN_WIDGETS),
        )
    }
}
