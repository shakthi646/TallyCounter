package com.ksp.tallycounter.data.backup

import android.content.Context
import android.net.Uri
import com.ksp.tallycounter.data.local.dao.CounterDao
import com.ksp.tallycounter.data.local.dao.EntryDao
import com.ksp.tallycounter.data.local.entity.CounterEntity
import com.ksp.tallycounter.data.local.entity.EntryEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private const val BACKUP_VERSION = 1

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val counterDao: CounterDao,
    private val entryDao: EntryDao,
) {
    suspend fun exportTo(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val counters = counterDao.getAll()
            val entries = entryDao.getAll()
            val json = JSONObject().apply {
                put("version", BACKUP_VERSION)
                put("exportedAt", System.currentTimeMillis())
                put("counters", JSONArray().apply { counters.forEach { put(it.toJson()) } })
                put("entries", JSONArray().apply { entries.forEach { put(it.toJson()) } })
            }
            context.contentResolver.openOutputStream(uri, "wt")?.use { os ->
                os.write(json.toString(2).toByteArray(Charsets.UTF_8))
            } ?: error("Could not open output stream")
            counters.size + entries.size
        }
    }

    suspend fun importFrom(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.use {
                it.readBytes().toString(Charsets.UTF_8)
            } ?: error("Could not open input stream")
            val root = JSONObject(text)
            require(root.optInt("version", 0) >= 1) { "Unsupported backup version" }

            val counterArr = root.optJSONArray("counters") ?: JSONArray()
            val entryArr = root.optJSONArray("entries") ?: JSONArray()

            val counters = (0 until counterArr.length()).map { counterFromJson(counterArr.getJSONObject(it)) }
            val entries = (0 until entryArr.length()).map { entryFromJson(entryArr.getJSONObject(it)) }

            counterDao.deleteAll()
            if (counters.isNotEmpty()) counterDao.upsertAll(counters)
            if (entries.isNotEmpty()) entryDao.insertAll(entries)
            counters.size + entries.size
        }
    }
}

private fun CounterEntity.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("name", name)
    put("iconKey", iconKey)
    put("colorHex", colorHex)
    put("unit", unit)
    put("stepValue", stepValue)
    put("countType", countType)
    if (goal != null) put("goal", goal) else put("goal", JSONObject.NULL)
    put("category", category)
    put("createdAt", createdAt)
    put("sortOrder", sortOrder)
    put("archived", archived)
}

private fun counterFromJson(j: JSONObject): CounterEntity = CounterEntity(
    id = j.optLong("id", 0L),
    name = j.getString("name"),
    iconKey = j.optString("iconKey", "circle"),
    colorHex = j.optString("colorHex", "#FFB69CFF"),
    unit = j.optString("unit", ""),
    stepValue = j.optInt("stepValue", 1),
    countType = j.optString("countType", "WHOLE"),
    goal = if (j.isNull("goal")) null else j.optInt("goal"),
    category = j.optString("category", ""),
    createdAt = j.optLong("createdAt", System.currentTimeMillis()),
    sortOrder = j.optInt("sortOrder", 0),
    archived = j.optBoolean("archived", false),
)

private fun EntryEntity.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("counterId", counterId)
    put("delta", delta)
    put("timestamp", timestamp)
    if (note != null) put("note", note) else put("note", JSONObject.NULL)
}

private fun entryFromJson(j: JSONObject): EntryEntity = EntryEntity(
    id = j.optLong("id", 0L),
    counterId = j.getLong("counterId"),
    delta = j.getInt("delta"),
    timestamp = j.getLong("timestamp"),
    note = if (j.isNull("note")) null else j.optString("note", ""),
)
