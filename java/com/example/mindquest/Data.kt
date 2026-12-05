package com.example.mindquest

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.TimeZone

/** Инициализирует локальное хранилище при старте приложения. */
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Store.init(this)
        Game.initClock(this)
        DisplaySettings.applyTheme(this)
    }
}

enum class Category(val key: String, val title: Int) {
    RIDDLES("riddles", R.string.category_riddle),
    LOGIC("logic", R.string.category_logic),
    MATH("math", R.string.category_math),
    SPECIAL("special", R.string.special_category),
    DAILY("daily", R.string.daily_title);

    companion object {
        // Existing saves used the previous key for level completions and the enum name for rounds.
        fun fromStored(value: String): Category? = when (value) {
            "premium", "PREMIUM" -> SPECIAL
            else -> entries.firstOrNull { it.key == value || it.name == value }
        }
    }
}

/** Аккаунт и прогресс игрока. Хранится локально в SharedPreferences (JSON). */
class User(
    var name: String,
    val email: String,
    var passHash: String,
    var stars: Int = Game.START_STARS,
    var lives: Int = Game.MAX_LIVES,
    var livesTs: Long = System.currentTimeMillis(),
    val levels: MutableMap<String, Int> = mutableMapOf(),
    var solved: Int = 0,
    var hintsUsed: Int = 0,
    var streak: Int = 0,
    var bestStreak: Int = 0,
    var lastActiveDay: Long = -1,
    var dailyDoneDay: Long = -1,
    var dailyCount: Int = 0,
    var totalStars: Int = 0,
    var perfectLevels: Int = 0,
    var round: SavedRound? = null,
    var activityDays: List<Long> = emptyList(),
    var lastCategory: Category? = null,
    var avatar: String = "",
    val legacyBadge: Boolean = false,
    var lifeBoot: Int = -1,
    var lifeElapsed: Long = 0,
) {
    /** Сколько уровней пройдено в категории. */
    fun passed(c: Category): Int = levels[c.key] ?: 0

    /** Текущий (следующий) уровень в категории, начиная с 1. */
    fun currentLevel(c: Category): Int = passed(c) + 1

    val totalLevel: Int get() = 1 + levels.values.sum()

    fun toJson(): JSONObject = JSONObject().apply {
        put("name", name); put("email", email); put("pass", passHash)
        put("stars", stars); put("lives", lives); put("livesTs", livesTs)
        if (lifeBoot >= 0) {
            put("lifeBoot", lifeBoot)
            put("lifeElapsed", lifeElapsed)
        }
        put("levels", JSONObject(levels.toMap()))
        put("solved", solved); put("hints", hintsUsed)
        put("streak", streak); put("bestStreak", bestStreak); put("lastDay", lastActiveDay)
        put("dailyDay", dailyDoneDay); put("dailyCount", dailyCount)
        put("totalStars", totalStars); put("perfect", perfectLevels)
        put("round", round?.toJson())
        put("activityDays", JSONArray(activityDays))
        put("lastCategory", lastCategory?.key)
        if (avatar.isNotEmpty()) put("avatar", avatar)
        if (legacyBadge) put("legacyBadge", true)
    }

    companion object {
        fun fromJson(o: JSONObject): User {
            val lv = mutableMapOf<String, Int>()
            o.optJSONObject("levels")?.let { levels ->
                levels.keys().forEach { storedKey ->
                    val key = Category.fromStored(storedKey)?.key ?: storedKey
                    lv[key] = maxOf(lv[key] ?: 0, levels.optInt(storedKey))
                }
            }
            val lastDay = o.optLong("lastDay", -1)
            val streak = o.optInt("streak")
            val activity = o.optJSONArray("activityDays")?.let { days ->
                List(days.length()) { days.optLong(it, -1) }.filter { it >= 0 }.distinct().sorted().takeLast(14)
            } ?: if (lastDay >= 0) List(streak.coerceIn(0, 7)) { lastDay - it }.filter { it >= 0 }
                else emptyList()
            return User(
                name = o.optString("name"),
                email = o.optString("email"),
                passHash = o.optString("pass"),
                stars = o.optInt("stars", Game.START_STARS),
                lives = o.optInt("lives", Game.MAX_LIVES).coerceIn(0, Game.MAX_LIVES),
                livesTs = o.optLong("livesTs", System.currentTimeMillis()),
                levels = lv,
                solved = o.optInt("solved"),
                hintsUsed = o.optInt("hints"),
                streak = streak,
                bestStreak = o.optInt("bestStreak"),
                lastActiveDay = lastDay,
                dailyDoneDay = o.optLong("dailyDay", -1),
                dailyCount = o.optInt("dailyCount"),
                totalStars = o.optInt("totalStars"),
                perfectLevels = o.optInt("perfect"),
                round = o.optJSONObject("round")?.let(SavedRound::fromJson),
                activityDays = activity,
                lastCategory = Category.fromStored(o.optString("lastCategory"))?.takeUnless { it == Category.DAILY },
                avatar = o.optString("avatar"),
                legacyBadge = o.optBoolean("legacyBadge", o.optLong("premiumUntil") > 0),
                lifeBoot = o.optInt("lifeBoot", -1),
                lifeElapsed = o.optLong("lifeElapsed"),
            )
        }
    }
}

/** Локальная «база» аккаунтов. Для облака замените реализацию на Firebase/свой сервер. */
object Store {
    const val MIN_NEW_PASSWORD = 12
    const val MAX_NEW_PASSWORD = 128
    private lateinit var prefs: SharedPreferences

    fun init(c: Context) {
        if (!::prefs.isInitialized) prefs = c.applicationContext.getSharedPreferences("mindquest", Context.MODE_PRIVATE)
    }

    private fun all(): JSONObject? = try {
        JSONObject(prefs.getString("users", null) ?: "{}")
    } catch (_: JSONException) {
        null
    } catch (_: ClassCastException) {
        null
    }

    private fun key(email: String) = email.trim().lowercase()

    fun save(u: User) {
        val email = key(u.email)
        if (email != currentEmail) return
        val users = all() ?: return
        val existing = users.optJSONObject(email) ?: return
        users.put(email, u.toJson().put("pass", existing.optString("pass")))
        prefs.edit { putString("users", users.toString()) }
    }

    fun delete(email: String) {
        val account = key(email)
        if (account != currentEmail) return
        val users = all() ?: return
        users.remove(account)
        prefs.edit {
            putString("users", users.toString())
            remove("current")
        }
    }

    private val currentEmail: String?
        get() = try {
            prefs.getString("current", null)
        } catch (_: ClassCastException) {
            null
        }

    val current: User?
        get() = currentEmail?.let { account ->
            all()?.optJSONObject(account)?.let(User::fromJson)?.takeIf { key(it.email) == account }
        }

    private val algorithm: PasswordHash.Algorithm
        get() = if (Build.VERSION.SDK_INT >= 26) PasswordHash.Algorithm.SHA256 else PasswordHash.Algorithm.SHA1

    /** @return текст ошибки или null при успехе. */
    suspend fun register(name: String, email: String, pass: String): Int? {
        if (pass.length !in MIN_NEW_PASSWORD..MAX_NEW_PASSWORD) return R.string.password_length_limit
        val account = key(email)
        val old = all() ?: return R.string.account_store_unavailable
        if (old.has(account)) return R.string.email_taken
        val hash = withContext(Dispatchers.Default) { PasswordHash.create(pass, algorithm) }
        val users = all() ?: return R.string.account_store_unavailable
        if (users.has(account)) return R.string.email_taken
        users.put(account, User(name = name.trim(), email = account, passHash = hash).toJson())
        prefs.edit {
            putString("users", users.toString())
            putString("current", account)
        }
        return null
    }

    suspend fun login(email: String, pass: String): Boolean {
        val account = key(email)
        val stored = all()?.optJSONObject(account)?.optString("pass") ?: return false
        val verified = withContext(Dispatchers.Default) {
            when {
                !PasswordHash.verify(account, pass, stored) -> null
                PasswordHash.needsUpgrade(stored, algorithm) -> PasswordHash.create(pass, algorithm)
                else -> stored
            }
        } ?: return false
        val users = all() ?: return false
        val user = users.optJSONObject(account) ?: return false
        if (user.optString("pass") != stored) return false
        prefs.edit {
            putString("current", account)
            if (verified != stored) {
                user.put("pass", verified)
                putString("users", users.toString())
            }
        }
        return true
    }

    suspend fun changePassword(oldPass: String, newPass: String): Boolean {
        if (newPass.length !in MIN_NEW_PASSWORD..MAX_NEW_PASSWORD) return false
        val account = currentEmail ?: return false
        val stored = all()?.optJSONObject(account)?.optString("pass") ?: return false
        val hash = withContext(Dispatchers.Default) {
            if (PasswordHash.verify(account, oldPass, stored)) PasswordHash.create(newPass, algorithm) else null
        } ?: return false
        if (currentEmail != account) return false
        val users = all() ?: return false
        val user = users.optJSONObject(account) ?: return false
        if (user.optString("pass") != stored) return false
        user.put("pass", hash)
        prefs.edit { putString("users", users.toString()) }
        return true
    }

    fun logout() { prefs.edit { remove("current") } }
}

/** Правила игры: жизни, награды, серии, достижения. */
object Game {
    const val START_STARS = 50
    const val MAX_LIVES = 3
    const val LIFE_REGEN_MS = 20 * 60 * 1000L
    const val REWARD = 10
    const val DAILY_REWARD = REWARD * 2
    const val HINT_COST = 5
    const val LEVEL_BONUS = 20
    const val QUESTIONS_PER_LEVEL = 10
    const val PASS_SCORE = 7

    internal data class LifeClock(val wall: Long, val elapsed: Long, val boot: Int)

    private var boot = -1

    internal fun initClock(context: Context) {
        boot = Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1)
    }

    private fun lifeClock() = LifeClock(System.currentTimeMillis(),
        if (boot >= 0) SystemClock.elapsedRealtime() else 0, boot)

    private fun sameBoot(user: User, clock: LifeClock) =
        clock.boot >= 0 && user.lifeBoot == clock.boot && user.lifeElapsed <= clock.elapsed

    private fun lifeAge(user: User, clock: LifeClock): Long = if (sameBoot(user, clock)) {
        val oldest = clock.elapsed - LIFE_REGEN_MS * MAX_LIVES
        clock.elapsed - user.lifeElapsed.coerceAtLeast(oldest)
    } else clock.wall - user.livesTs.coerceIn(0, clock.wall)

    private fun recordLifeAge(user: User, age: Long, clock: LifeClock) {
        user.livesTs = (clock.wall - age).coerceAtLeast(0)
        user.lifeBoot = clock.boot
        user.lifeElapsed = clock.elapsed - age
    }

    fun today(now: Long = System.currentTimeMillis()): Long =
        (now + TimeZone.getDefault().getOffset(now)) / 86_400_000L

    fun refreshLives(u: User): Boolean = refreshLives(u, lifeClock())

    internal fun refreshLives(u: User, clock: LifeClock): Boolean {
        if (u.lives >= MAX_LIVES) return false
        val age = lifeAge(u, clock)
        val gained = (age / LIFE_REGEN_MS).coerceAtMost((MAX_LIVES - u.lives).toLong()).toInt()
        val needsAnchor = if (clock.boot >= 0) !sameBoot(u, clock) else u.livesTs > clock.wall
        if (gained == 0 && !needsAnchor) return false
        u.lives += gained
        recordLifeAge(u, if (u.lives == MAX_LIVES) 0 else age % LIFE_REGEN_MS, clock)
        return true
    }

    fun loseLife(u: User) {
        if (u.lives == MAX_LIVES) recordLifeAge(u, 0, lifeClock())
        u.lives--
    }

    fun msToNextLife(u: User): Long = msToNextLife(u, lifeClock())

    internal fun msToNextLife(u: User, clock: LifeClock): Long =
        if (u.lives >= MAX_LIVES) 0 else (LIFE_REGEN_MS - lifeAge(u, clock)).coerceAtLeast(0)

    fun formatMs(ms: Long): String {
        val s = ms / 1000
        return "%d:%02d".format(s / 60, s % 60)
    }

    /** Ежедневная серия: вызывается при открытии главного экрана. */
    fun touchStreak(u: User, t: Long = today()) {
        if (u.lastActiveDay >= t) return
        u.streak = if (u.lastActiveDay == t - 1) u.streak + 1 else 1
        u.bestStreak = maxOf(u.bestStreak, u.streak)
        u.lastActiveDay = t
        u.activityDays = (u.activityDays + t).distinct().sorted().takeLast(14)
    }

    fun dailyDone(u: User, day: Long = today()) = u.dailyDoneDay >= day

    class Achievement(val title: Int, val desc: Int, val icon: Int, val target: Int? = null,
        val count: (User) -> Int) {
        fun unlocked(user: User) = count(user) >= (target ?: 1)
    }

    val achievements = listOf(
        Achievement(R.string.ach_first, R.string.first_goal, R.drawable.mq_ic_check, 1) { it.solved },
        Achievement(R.string.ach_warm, R.string.warm_goal, R.drawable.mq_ic_flame, 10) { it.solved },
        Achievement(R.string.ach_expert, R.string.expert_goal, R.drawable.mq_ic_medal, 50) { it.solved },
        Achievement(R.string.ach_genius, R.string.genius_goal, R.drawable.mq_play_bulb, 200) { it.solved },
        Achievement(R.string.ach_perfect, R.string.perfect_goal, R.drawable.mq_ic_shield, 1) { it.perfectLevels },
        Achievement(R.string.ach_explorer, R.string.explorer_goal, R.drawable.mq_ic_progress, 10) { it.totalLevel },
        Achievement(R.string.ach_stars, R.string.star_goal, R.drawable.mq_ic_star, 500) { it.totalStars },
        Achievement(R.string.ach_regular, R.string.regular_goal, R.drawable.mq_ic_calendar, 3) { it.bestStreak },
        Achievement(R.string.ach_week, R.string.week_goal, R.drawable.mq_ic_calendar, 7) { it.bestStreak },
        Achievement(R.string.daily_title, R.string.daily_goal, R.drawable.mq_ic_riddle, 5) { it.dailyCount },
        Achievement(R.string.ach_logician, R.string.logic_goal, R.drawable.mq_ic_logic, 3) { it.passed(Category.LOGIC) },
        Achievement(R.string.ach_math, R.string.math_goal, R.drawable.mq_ic_math, 3) { it.passed(Category.MATH) },
    )

    private val earlyBadge = Achievement(R.string.early_badge, R.string.early_badge_description,
        R.drawable.mq_ic_medal) { if (it.legacyBadge) 1 else 0 }

    fun achievementsFor(user: User) = if (user.legacyBadge) achievements + earlyBadge else achievements
}
