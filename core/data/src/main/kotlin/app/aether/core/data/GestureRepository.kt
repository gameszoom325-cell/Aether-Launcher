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
        val persisted = rows.mapNotNull { it.toModel() }
        if (persisted.isEmpty()) {
            defaultBindings()
        } else {
            val byTrigger = persisted.associateBy { it.trigger }
            GestureTrigger.entries.map { trigger ->
                byTrigger[trigger] ?: GestureBinding(trigger, defaultActionFor(trigger))
            }
        }
    }

    suspend fun updateBinding(binding: GestureBinding) = withContext(Dispatchers.IO) {
        gestureDao.upsertAll(listOf(binding.toEntity()))
    }

    suspend fun resetToDefaults() = withContext(Dispatchers.IO) {
        gestureDao.clearAll()
        gestureDao.upsertAll(defaultBindings().map { it.toEntity() })
    }

    companion object {
        fun defaultActionFor(trigger: GestureTrigger): GestureActionType = when (trigger) {
            GestureTrigger.SWIPE_UP -> GestureActionType.OPEN_APP_DRAWER
            GestureTrigger.SWIPE_DOWN -> GestureActionType.EXPAND_NOTIFICATIONS
            GestureTrigger.SWIPE_LEFT -> GestureActionType.OPEN_WIDGETS
            GestureTrigger.SWIPE_RIGHT -> GestureActionType.OPEN_SEARCH
            GestureTrigger.DOUBLE_TAP -> GestureActionType.OPEN_SEARCH
            GestureTrigger.LONG_PRESS -> GestureActionType.OPEN_SETTINGS
            GestureTrigger.PINCH_IN -> GestureActionType.OPEN_WIDGETS
            GestureTrigger.TWO_FINGER_TAP -> GestureActionType.OPEN_QUICK_SETTINGS
        }

        fun defaultBindings(): List<GestureBinding> = GestureTrigger.entries.map { trigger ->
            GestureBinding(trigger, defaultActionFor(trigger))
        }
    }
}
