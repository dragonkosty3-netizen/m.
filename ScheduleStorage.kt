package com.example.schedulewidget

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ScheduleItem(val time: String, val title: String)

object ScheduleStorage {
    private const val PREFS = "schedule_prefs"
    private const val KEY = "items"

    fun load(context: Context): List<ScheduleItem> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY, null) ?: return defaultItems()
        val array = JSONArray(raw)
        return List(array.length()) { i ->
            val obj = array.getJSONObject(i)
            ScheduleItem(obj.getString("time"), obj.getString("title"))
        }.sortedBy { it.time }
    }

    fun save(context: Context, items: List<ScheduleItem>) {
        val array = JSONArray()
        items.sortedBy { it.time }.forEach { item ->
            array.put(JSONObject().apply {
                put("time", item.time)
                put("title", item.title)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, array.toString())
            .apply()
    }

    private fun defaultItems() = listOf(
        ScheduleItem("09:00", "Утренний стендап"),
        ScheduleItem("13:00", "Обед"),
        ScheduleItem("16:30", "Английский")
    )
}
