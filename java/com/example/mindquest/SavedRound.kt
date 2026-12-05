package com.example.mindquest

import org.json.JSONObject
import java.util.UUID

data class SavedRound(
    val category: Category,
    val level: Int,
    val day: Long,
    val practice: Boolean,
    val id: String = UUID.randomUUID().toString(),
    var index: Int = 0,
    var correct: Int = 0,
    var mistakes: Int = 0,
    var skipped: Int = 0,
    var earned: Int = 0,
    var attempts: Int = 0,
    var hint: Boolean = false,
    var draft: String = "",
) {
    fun advance() {
        index++
        attempts = 0
        hint = false
        draft = ""
    }

    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("category", category.key).put("level", level)
        .put("day", day).put("practice", practice).put("index", index)
        .put("correct", correct).put("mistakes", mistakes).put("skipped", skipped)
        .put("earned", earned).put("attempts", attempts).put("hint", hint).put("draft", draft)

    companion object {
        fun fromJson(json: JSONObject): SavedRound? = runCatching {
            SavedRound(
                requireNotNull(Category.fromStored(json.getString("category"))), json.getInt("level"),
                json.getLong("day"), json.getBoolean("practice"), json.getString("id"),
                json.getInt("index"), json.getInt("correct"), json.getInt("mistakes"),
                json.getInt("skipped"), json.getInt("earned"), json.getInt("attempts"),
                json.getBoolean("hint"), json.optString("draft"),
            )
        }.getOrNull()
    }
}
