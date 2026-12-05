package com.iosuilauncher.data.repository

import com.iosuilauncher.data.dao.NotificationDao
import com.iosuilauncher.data.model.GroupedNotifications
import com.iosuilauncher.data.model.NotificationItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NotificationRepository @javax.inject.Inject constructor(
    private val dao: NotificationDao
) {
    private val _active = MutableStateFlow<List<NotificationItem>>(emptyList())
    private val _ongoing = MutableStateFlow<List<NotificationItem>>(emptyList())
    private val _grouped = MutableStateFlow<List<GroupedNotifications>>(emptyList())
    val active = _active
    val ongoing = _ongoing
    val grouped = _grouped

    init { observe() }

    private fun observe() = kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
        combine(dao.getActive(), dao.getOngoing(), dao.getRecent()) { a, o, r ->
            val all = (a + o + r).distinctBy { it.key }
            _active.value = all.filter { !it.isOngoing }
            _ongoing.value = all.filter { it.isOngoing }
            buildGrouped(all)
        }
    }

    private fun buildGrouped(list: List<NotificationItem>) {
        val groups = list.filter { it.isGroup || it.groupKey != null }
            .groupBy { it.groupKey ?: it.key }
            .map { (k, v) ->
                val s = v.find { it.isGroup } ?: v.maxByOrNull { it.timestamp }!!
                GroupedNotifications(k, s, v.filter { it.key != s.key })
            }
        _grouped.value = groups
    }

    suspend fun add(n: NotificationItem) = dao.insert(n)
    suspend fun update(n: NotificationItem) = dao.update(n)
    suspend fun dismiss(key: String) = dao.dismiss(key)
    suspend fun dismissAll(pkg: String) = dao.dismissAll(pkg)
    suspend fun clearOld() = dao.deleteOld(System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000)
    suspend fun unreadCount() = dao.getUnreadCount()
}