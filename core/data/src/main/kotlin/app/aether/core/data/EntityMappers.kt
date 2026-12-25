package app.aether.core.data

import app.aether.core.database.AppEntryEntity
import app.aether.core.database.FolderEntity
import app.aether.core.database.GestureBindingEntity
import app.aether.core.model.AppEntry
import app.aether.core.model.FolderInfo
import app.aether.core.model.GestureActionType
import app.aether.core.model.GestureBinding
import app.aether.core.model.GestureTrigger

internal fun AppEntryEntity.toModel(): AppEntry = AppEntry(
    key = key,
    packageName = packageName,
    activityName = activityName,
    userSerial = userSerial,
    label = label,
    normalizedLabel = normalizedLabel,
    customLabel = customLabel,
    isPinnedHome = isPinnedHome,
    homeRank = homeRank,
    isPinnedDrawer = isPinnedDrawer,
    drawerRank = drawerRank,
    isHidden = isHidden,
    isWorkProfile = isWorkProfile,
    lastUpdatedMs = lastUpdatedMs,
)

internal fun AppEntry.toEntity(): AppEntryEntity = AppEntryEntity(
    key = key,
    packageName = packageName,
    activityName = activityName,
    userSerial = userSerial,
    label = label,
    normalizedLabel = normalizedLabel,
    customLabel = customLabel,
    isPinnedHome = isPinnedHome,
    homeRank = homeRank,
    isPinnedDrawer = isPinnedDrawer,
    drawerRank = drawerRank,
    isHidden = isHidden,
    isWorkProfile = isWorkProfile,
    lastUpdatedMs = lastUpdatedMs,
)

internal fun FolderEntity.toModel(itemKeys: List<String>): FolderInfo = FolderInfo(
    id = id,
    title = title,
    homeRank = homeRank,
    itemKeys = itemKeys,
)

internal fun GestureBindingEntity.toModel(): GestureBinding? {
    val t = runCatching { GestureTrigger.valueOf(trigger) }.getOrNull() ?: return null
    val a = runCatching { GestureActionType.valueOf(actionType) }.getOrNull() ?: return null
    return GestureBinding(trigger = t, actionType = a, actionTarget = actionTarget)
}

internal fun GestureBinding.toEntity(): GestureBindingEntity = GestureBindingEntity(
    trigger = trigger.name,
    actionType = actionType.name,
    actionTarget = actionTarget,
)
