package com.example.mindquest

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputFilter
import android.text.InputType
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatEditText
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.navigation.NavigationBarView
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.text.NumberFormat
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

// ───────────── Вспомогательные функции ─────────────

/** Подчёркивает «ссылочные» тексты, как в макете. */
private fun TextView.underline() { paintFlags = paintFlags or Paint.UNDERLINE_TEXT_FLAG }

private inline fun <reified T : AppCompatActivity> Context.go() =
    startActivity(Intent(this, T::class.java))

/** Открывает экран и очищает стек (после входа/выхода). */
private inline fun <reified T : AppCompatActivity> Context.goClear() =
    startActivity(Intent(this, T::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))

private fun Context.toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

private fun Context.dp(v: Int) = (v * resources.displayMetrics.density).toInt()

private fun Context.color(id: Int) = ContextCompat.getColor(this, id)

private fun ImageView.tint(color: Int) { imageTintList = ColorStateList.valueOf(color) }

private fun Context.dialog() = MaterialAlertDialogBuilder(this)

private fun Context.field(hint: String, type: Int, value: String = ""): EditText = AppCompatEditText(this).apply {
    this.hint = hint
    setSingleLine()
    inputType = type
    if (type == TYPE_PASSWORD) protectPassword()
    setText(value)
    setTextAppearance(R.style.TextAppearance_MindQuest_Body)
    typeface = ResourcesCompat.getFont(context, R.font.onest_regular)
    minHeight = dp(48)
    setHintTextColor(color(R.color.mq_muted))
}

private fun Context.form(vararg views: View): View = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(dp(24), dp(8), dp(24), 0)
    views.forEach { addView(it) }
}

private val TYPE_PASSWORD = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
private val TYPE_NAME = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PERSON_NAME or InputType.TYPE_TEXT_FLAG_CAP_WORDS

private fun EditText.protectPassword() {
    isSaveEnabled = false
    transformationMethod = PasswordTransformationMethod.getInstance()
    if (Build.VERSION.SDK_INT >= 26) imeOptions = imeOptions or EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
}

private fun validEmail(s: String) = Patterns.EMAIL_ADDRESS.matcher(s).matches()

// ───────────── Приветствие ─────────────

class WelcomeActivity : QuestActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Store.current != null) { goClear<HomeActivity>(); finish(); return }
        setContentView(R.layout.activity_welcome)
        findViewById<View>(R.id.btnDisplaySettings).setOnClickListener { showDisplaySettings() }
        findViewById<TextView>(R.id.btnStart).setOnClickListener { go<RegisterActivity>() }
        findViewById<TextView>(R.id.btnLogin).setOnClickListener { go<LoginActivity>() }
    }
}

// ───────────── Вход ─────────────

class LoginActivity : QuestActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPass = findViewById<EditText>(R.id.etPassword).apply { protectPassword() }

        findViewById<TextView>(R.id.tvRegister).apply { underline(); setOnClickListener { go<RegisterActivity>(); finish() } }
        val login = findViewById<TextView>(R.id.btnLogin)
        login.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass = etPass.text.toString()
            when {
                !validEmail(email) -> etEmail.error = getString(R.string.email_invalid)
                pass.isEmpty() -> etPass.error = getString(R.string.password_required)
                else -> {
                    login.isEnabled = false
                    lifecycleScope.launch {
                        if (Store.login(email, pass)) {
                            toast(getString(R.string.welcome_back, Store.current?.name))
                            goClear<HomeActivity>()
                        } else {
                            etPass.error = getString(R.string.sign_in_failed)
                            login.isEnabled = true
                        }
                    }
                }
            }
        }
    }

}

// ───────────── Регистрация ─────────────

class RegisterActivity : QuestActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPass = findViewById<EditText>(R.id.etPassword).apply { protectPassword() }

        findViewById<TextView>(R.id.tvLogin).apply { underline(); setOnClickListener { go<LoginActivity>(); finish() } }
        val register = findViewById<TextView>(R.id.btnRegister)
        register.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val pass = etPass.text.toString()
            when {
                name.length < 2 -> etName.error = getString(R.string.name_min)
                name.length > 20 -> etName.error = getString(R.string.name_max)
                !validEmail(email) -> etEmail.error = getString(R.string.email_invalid)
                pass.length !in Store.MIN_NEW_PASSWORD..Store.MAX_NEW_PASSWORD ->
                    etPass.error = getString(R.string.password_length_limit, Store.MIN_NEW_PASSWORD, Store.MAX_NEW_PASSWORD)
                else -> {
                    register.isEnabled = false
                    lifecycleScope.launch {
                        val error = Store.register(name, email, pass)
                        if (error == null) {
                            toast(getString(R.string.account_created))
                            goClear<HomeActivity>()
                        } else {
                            etEmail.error = getString(error)
                            register.isEnabled = true
                        }
                    }
                }
            }
        }
    }
}

// ───────────── Главная ─────────────

class HomeActivity : QuestActivity() {
    companion object {
        fun openHome(context: Context) {
            context.startActivity(Intent(context, HomeActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra("show_home", true))
        }
    }

    private val sections = mapOf(
        R.id.nav_home to R.id.section_home, R.id.nav_play to R.id.section_play,
        R.id.nav_progress to R.id.section_progress, R.id.nav_profile to R.id.section_profile
    )
    private var selected = R.id.nav_home
    private val positions = Bundle()
    private var opening = false
    private var replaceRound: AlertDialog? = null
    private lateinit var backToHome: androidx.activity.OnBackPressedCallback

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra("show_home", false)) {
            findViewById<NavigationBarView>(R.id.home_navigation).selectedItemId = R.id.nav_home
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        positions.putInt(selected.toString(), findViewById<View>(R.id.home_scroll).scrollY)
        outState.putInt("section", selected)
        outState.putBundle("positions", positions)
        super.onSaveInstanceState(outState)
    }

    private fun showSection(id: Int) {
        val scroll = findViewById<android.widget.ScrollView>(R.id.home_scroll)
        if (id != selected) positions.putInt(selected.toString(), scroll.scrollY)
        selected = id
        sections.forEach { (tab, view) -> findViewById<View>(view).isVisible = tab == id }
        backToHome.isEnabled = id != R.id.nav_home
        val y = positions.getInt(id.toString())
        scroll.post { if (selected == id) scroll.scrollTo(0, y) }
    }

    private fun openRound(category: Category, level: Int? = null) {
        val u = Store.current ?: return
        if (opening || replaceRound?.isShowing == true) return
        val requestedLevel = level ?: if (category == Category.DAILY) 1 else u.currentLevel(category)
        fun launch() {
            opening = true
            QuestionActivity.start(this, category, requestedLevel)
        }
        val previous = u.round
        if (previous != null && (previous.category != category || previous.level != requestedLevel) &&
            (previous.category != Category.DAILY || previous.day == Game.today())) {
            replaceRound = dialog().setTitle(R.string.mq_replace_title)
                .setMessage(R.string.mq_replace_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.mq_start_new) { _, _ -> launch() }.show()
        } else launch()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Store.current == null) { goClear<WelcomeActivity>(); finish(); return }
        WindowCompat.enableEdgeToEdge(window)
        setContentView(R.layout.activity_home)
        configureHomeLayout()

        findViewById<MaterialButton>(R.id.btnPlay).setOnClickListener {
            val u = Store.current ?: return@setOnClickListener
            if (Game.dailyDone(u)) renderDaily(u)
            else openRound(Category.DAILY)
        }
        findViewById<View>(R.id.cardRiddles).setOnClickListener { openRound(Category.RIDDLES) }
        findViewById<View>(R.id.cardLogic).setOnClickListener { openRound(Category.LOGIC) }
        findViewById<View>(R.id.cardMath).setOnClickListener { openRound(Category.MATH) }
        findViewById<View>(R.id.cardSpecial).setOnClickListener { openRound(Category.SPECIAL) }
        configureProfile()
        val navigation = findViewById<NavigationBarView>(R.id.home_navigation)
        navigation.backgroundTintList = null
        navigation.setBackgroundColor(color(R.color.mq_surface))
        backToHome = onBackPressedDispatcher.addCallback(this, false) {
            navigation.selectedItemId = R.id.nav_home
        }
        savedInstanceState?.getBundle("positions")?.let(positions::putAll)
        selected = savedInstanceState?.getInt("section", R.id.nav_home) ?: R.id.nav_home
        navigation.selectedItemId = selected
        showSection(selected)
        navigation.setOnItemSelectedListener { item -> showSection(item.itemId); true }
        findViewById<View>(R.id.home_play).setOnClickListener { navigation.selectedItemId = R.id.nav_play }
        findViewById<View>(R.id.home_resume).setOnClickListener {
            val u = Store.current ?: return@setOnClickListener
            val round = resumableRound(u)
            if (round == null) openRound(startCategory(u))
            else openRound(round.category, round.level)
        }
        findViewById<View>(R.id.play_resume).setOnClickListener {
            Store.current?.let(::resumableRound)?.let { openRound(it.category, it.level) }
        }
        findViewById<View>(R.id.home_riddles).setOnClickListener { openRound(Category.RIDDLES) }
        findViewById<View>(R.id.home_logic).setOnClickListener { openRound(Category.LOGIC) }
        findViewById<View>(R.id.home_math).setOnClickListener { openRound(Category.MATH) }
        findViewById<MaterialButton>(R.id.tvLives).setOnClickListener {
            val u = Store.current ?: return@setOnClickListener
            if (Game.refreshLives(u)) Store.save(u)
            renderCounters(u)
            renderDaily(u)
            val message = when {
                u.lives >= Game.MAX_LIVES -> getString(R.string.lives_full)
                else -> getString(R.string.next_life, Game.formatMs(Game.msToNextLife(u)))
            }
            dialog().setTitle(R.string.mq_lives_title).setMessage(message)
                .setPositiveButton(R.string.ok_label, null).show()
        }
    }

    override fun onResume() {
        super.onResume()
        val u = Store.current ?: return
        opening = false
        val previousDay = u.lastActiveDay
        val livesChanged = Game.refreshLives(u)
        Game.touchStreak(u)
        if (livesChanged || u.lastActiveDay != previousDay) Store.save(u)
        onResumeContent(u)
        DailyReminder.sync(this)
        openDailyFromReminder()
    }

    private fun openDailyFromReminder() {
        if (intent.action != DailyReminder.OPEN_DAILY) return
        intent.action = null
        val user = Store.current ?: return
        findViewById<NavigationBarView>(R.id.home_navigation).selectedItemId = R.id.nav_home
        if (!Game.dailyDone(user)) openRound(Category.DAILY)
    }

    private fun resumableRound(u: User): SavedRound? = u.round?.takeIf {
        when (it.category) {
            Category.DAILY -> it.day == Game.today() && !Game.dailyDone(u)
            else -> true
        }
    }

    private fun startCategory(u: User) =
        u.lastCategory ?: Category.RIDDLES

    private fun onResumeContent(u: User) {
        val round = resumableRound(u)
        val category = round?.category ?: startCategory(u)
        val level = round?.level ?: u.currentLevel(category)
        val categoryName = getString(if (category == Category.RIDDLES) R.string.t_zagadki else category.title)
        findViewById<TextView>(R.id.home_continue_title).setText(
            if (round == null) R.string.mq_home_first_title else R.string.mq_home_continue
        )
        findViewById<TextView>(R.id.home_continue_detail).text = getString(
            R.string.mq_home_resume_detail, categoryName, getString(R.string.mq_home_level, level)
        )
        findViewById<MaterialButton>(R.id.home_resume).setText(
            if (round == null) R.string.mq_home_first_action else R.string.mq_resume
        )
        findViewById<View>(R.id.play_resume).isVisible = round != null
        renderWeek(u)
        renderProfile(u)
        renderProgress(u)
        renderCounters(u)
        renderDaily(u)
        renderCategory(u, Category.RIDDLES, R.id.cardRiddles, R.string.t_zagadki,
            R.drawable.mq_play_bulb, R.color.mq_play_riddles)
        renderCategory(u, Category.LOGIC, R.id.cardLogic, R.string.t_logika,
            R.drawable.mq_play_geometry, R.color.mq_play_logic)
        renderCategory(u, Category.MATH, R.id.cardMath, R.string.t_matematika,
            R.drawable.mq_play_formula, R.color.mq_play_math)
        renderCategory(u, Category.SPECIAL, R.id.cardSpecial, R.string.special_category,
            R.drawable.mq_daily_puzzle, R.color.mq_play_special)
    }

    private fun renderWeek(u: User) {
        findViewById<TextView>(R.id.home_streak_count).text =
            resources.getQuantityString(R.plurals.mq_home_streak_days, u.streak, u.streak)
        val week = findViewById<LinearLayout>(R.id.home_week)
        val today = Game.today()
        val utc = TimeZone.getTimeZone("UTC")
        val configuration = resources.configuration
        val locale = configuration.locales[0]
        val compactWeek = configuration.screenWidthDp < 360 || configuration.fontScale >= 1.3f
        val calendar = Calendar.getInstance(utc).apply { timeInMillis = today * 86_400_000L }
        val monday = today - (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val weekday = SimpleDateFormat("EEE", locale).apply { timeZone = utc }
        val number = SimpleDateFormat("d", locale).apply { timeZone = utc }
        val full = SimpleDateFormat("EEEE, d MMMM", locale).apply { timeZone = utc }
        for (index in 0..6) {
            val cell = week.getChildAt(index) ?: layoutInflater.inflate(R.layout.editorial_week_day, week, false)
                .also(week::addView)
            val day = monday + index
            val date = Date(day * 86_400_000L)
            val active = day in u.activityDays
            cell.setBackgroundResource(if (day == today) R.drawable.mq_week_today else 0)
            val label = weekday.format(date)
            cell.findViewById<TextView>(R.id.week_label).text = if (compactWeek) label.take(1) else label
            cell.findViewById<TextView>(R.id.week_number).apply {
                text = number.format(date)
                isVisible = !active
            }
            cell.findViewById<View>(R.id.week_mark).isVisible = active
            val dayLabel = full.format(date)
            cell.contentDescription = getString(
                if (active) R.string.mq_week_visited else R.string.mq_week_unmarked,
                if (day == today) getString(R.string.mq_week_today, dayLabel) else dayLabel
            )
        }
    }

    private fun configureHomeLayout() {
        val configuration = resources.configuration
        val root = findViewById<View>(R.id.home_root)
        val bottomSurface = findViewById<View>(R.id.home_navigation_surface)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, windowInsets ->
            val safe = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(safe.left, safe.top, safe.right, if (bottomSurface == null) safe.bottom else 0)
            bottomSurface?.setPadding(0, 0, 0, safe.bottom)
            WindowInsetsCompat.CONSUMED
        }
        ViewCompat.requestApplyInsets(root)
        findViewById<View>(R.id.home_scroll).isSaveEnabled = false

        ViewCompat.setAccessibilityHeading(findViewById(R.id.home_title), true)
        ViewCompat.setAccessibilityHeading(findViewById(R.id.tvDailyTitle), true)
        ViewCompat.setAccessibilityHeading(findViewById(R.id.play_title), true)
        ViewCompat.setAccessibilityHeading(findViewById(R.id.progress_title), true)
        ViewCompat.setAccessibilityHeading(findViewById(R.id.progress_achievement_title), true)
        for (heading in intArrayOf(R.id.home_continue_title, R.id.home_puzzles_title, R.id.home_streak_title)) {
            ViewCompat.setAccessibilityHeading(findViewById(heading), true)
        }
        for (row in intArrayOf(R.id.cardRiddles, R.id.cardLogic, R.id.cardMath, R.id.cardSpecial)) {
            val card = findViewById<View>(row)
            ViewCompat.setScreenReaderFocusable(card, true)
            card.findViewById<ImageView>(R.id.play_card_art).apply {
                if (configuration.screenWidthDp < 360) {
                    layoutParams = layoutParams.apply { width = dp(56); height = dp(56) }
                }
                isVisible = configuration.fontScale < 1.5f
            }
        }
        setResourceIcon(findViewById(R.id.tvStars), R.drawable.mq_ic_star)

        if (configuration.screenWidthDp < 360 || configuration.fontScale >= 1.3f) {
            findViewById<LinearLayout>(R.id.home_heading).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.START
            }
            findViewById<View>(R.id.home_heading_space).isVisible = false
        }
        if (configuration.fontScale >= 1.5f) {
            findViewById<LinearLayout>(R.id.home_resources).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.START
            }
            findViewById<View>(R.id.home_daily_illustration).isVisible = false
        }
    }

    private fun renderCounters(u: User) {
        findViewById<MaterialButton>(R.id.tvLives).text =
            resources.getQuantityString(R.plurals.mq_home_lives, u.lives, u.lives)
        findViewById<TextView>(R.id.tvStars).text = resources.getQuantityString(R.plurals.mq_home_stars, u.stars, u.stars)
    }

    private fun renderDaily(u: User) {
        val locale = resources.configuration.locales[0]
        val datePattern = android.text.format.DateFormat.getBestDateTimePattern(locale, "dMMMM")
        findViewById<TextView>(R.id.home_date).text = java.text.SimpleDateFormat(datePattern, locale).format(Date())

        val done = Game.dailyDone(u)
        findViewById<MaterialButton>(R.id.btnPlay).isVisible = !done
        val status = findViewById<TextView>(R.id.tvDailySub)
        val reward = Game.DAILY_REWARD
        val waiting = u.lives <= 0
        status.text = when {
            done -> getString(R.string.mq_daily_tomorrow)
            waiting -> getString(R.string.mq_daily_wait, Game.formatMs(Game.msToNextLife(u)))
            else -> resources.getQuantityString(R.plurals.mq_home_stars, reward, reward)
        }
        val icon = when {
            done -> R.drawable.mq_ic_check
            waiting -> R.drawable.mq_ic_heart
            else -> R.drawable.mq_ic_star
        }
        setResourceIcon(status, icon)
    }

    private fun setResourceIcon(view: TextView, icon: Int) {
        val size = resources.getDimensionPixelSize(R.dimen.mq_icon_small)
        val drawable = ContextCompat.getDrawable(this, icon)?.apply { setBounds(0, 0, size, size) }
        view.setCompoundDrawablesRelative(drawable, null, null, null)
    }

    private fun renderCategory(u: User, category: Category, rowId: Int, title: Int, art: Int, surface: Int) {
        val card = findViewById<MaterialCardView>(rowId)
        card.setCardBackgroundColor(color(surface))
        card.findViewById<ImageView>(R.id.play_card_art).setImageResource(art)
        val heading = card.findViewById<TextView>(R.id.play_card_title)
        heading.setText(title)
        val summary = card.findViewById<TextView>(R.id.play_card_summary)
        val progress = card.findViewById<ProgressBar>(R.id.play_card_progress)
        val level = u.currentLevel(category)
        val correct = u.round?.takeIf { it.category == category && it.level == level }?.correct ?: 0
        progress.max = Game.QUESTIONS_PER_LEVEL
        progress.progress = correct
        summary.text = getString(R.string.mq_play_progress, getString(R.string.mq_home_level, level),
            correct, Game.QUESTIONS_PER_LEVEL)
    }

    private val avatarOptions = listOf(
        Triple("", R.string.profile_avatar_initial, 0),
        Triple("bulb", R.string.profile_avatar_bulb, R.drawable.mq_play_bulb),
        Triple("shapes", R.string.profile_avatar_shapes, R.drawable.mq_play_geometry),
        Triple("formula", R.string.profile_avatar_formula, R.drawable.mq_play_formula),
    )
    private lateinit var avatarValue: TextView
    private lateinit var themeValue: TextView
    private lateinit var languageValue: TextView
    private lateinit var reminderValue: TextView
    private lateinit var feedbackValue: TextView

    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        DailyReminder.sync(this)
        renderProfileSettings()
    }

    private fun configureProfile() {
        for (heading in intArrayOf(R.id.profile_title, R.id.profile_personal_title,
            R.id.profile_settings_title, R.id.profile_account_title)) {
            ViewCompat.setAccessibilityHeading(findViewById(heading), true)
        }
        findViewById<View>(R.id.profile_edit).setOnClickListener { changeName() }
        avatarValue = profileRow(R.id.profile_personal_rows, R.drawable.mq_ic_profile,
            R.string.profile_avatar, action = ::chooseAvatar)
        themeValue = profileRow(R.id.profile_personal_rows, R.drawable.mq_ic_theme,
            R.string.theme_setting) { selectTheme(::renderProfileSettings) }
        languageValue = profileRow(R.id.profile_personal_rows, R.drawable.mq_ic_language,
            R.string.language_setting, action = ::selectLanguage)
        reminderValue = profileRow(R.id.profile_settings_rows, R.drawable.mq_ic_bell,
            R.string.profile_notifications, action = ::chooseReminders)
        feedbackValue = profileRow(R.id.profile_settings_rows, R.drawable.mq_ic_sound,
            R.string.profile_feedback, action = ::chooseFeedback)
        profileRow(R.id.profile_account_rows, R.drawable.mq_ic_shield,
            R.string.profile_security, action = ::showAccountSecurity)
        findViewById<View>(R.id.tvLogout).setOnClickListener {
            dialog().setTitle(R.string.logout_title).setMessage(R.string.logout_body)
                .setPositiveButton(R.string.logout_action) { _, _ ->
                    Store.logout()
                    DailyReminder.sync(this)
                    goClear<WelcomeActivity>()
                }
                .setNegativeButton(R.string.cancel_label, null).show()
        }
    }

    private fun profileRow(groupId: Int, icon: Int, label: Int, action: () -> Unit): TextView {
        val group = findViewById<LinearLayout>(groupId)
        if (group.childCount > 0) {
            group.addView(View(this).apply { setBackgroundResource(R.color.mq_divider) },
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    resources.getDimensionPixelSize(R.dimen.mq_line)))
        }
        val row = layoutInflater.inflate(R.layout.editorial_profile_row, group, false)
        row.findViewById<ImageView>(R.id.profile_row_icon).setImageResource(icon)
        row.findViewById<TextView>(R.id.profile_row_label).setText(label)
        val value = row.findViewById<TextView>(R.id.profile_row_value)
        value.isVisible = groupId != R.id.profile_account_rows
        ViewCompat.setScreenReaderFocusable(row, true)
        row.setOnClickListener { action() }
        group.addView(row)
        return value
    }

    private fun renderProfile(u: User) {
        val (_, title, art) = avatarOptions.firstOrNull { it.first == u.avatar } ?: avatarOptions.first()
        findViewById<TextView>(R.id.tvAvatar).apply {
            val first = u.name.trim()
            text = if (first.isEmpty()) "" else String(Character.toChars(first.codePointAt(0)))
                .uppercase(resources.configuration.locales[0])
            isVisible = art == 0
        }
        findViewById<ImageView>(R.id.profile_avatar_art).apply {
            setImageResource(art)
            isVisible = art != 0
        }
        findViewById<TextView>(R.id.tvName).text = u.name
        findViewById<TextView>(R.id.tvEmail).text = u.email
        avatarValue.setText(title)
        renderProfileSettings()
    }

    private fun renderProfileSettings() {
        themeValue.setText(DisplaySettings.themeTitles[DisplaySettings.themeIndex(this)])
        languageValue.text = languageName()
        reminderValue.setText(when {
            !DailyReminder.enabled(this) -> R.string.profile_off
            !DailyReminder.canNotify(this) -> R.string.profile_notifications_blocked
            else -> R.string.profile_reminder_time
        })
        val sound = PlayFeedback.isEnabled(this, PlayFeedback.SOUND)
        val vibration = PlayFeedback.isEnabled(this, PlayFeedback.VIBRATION)
        feedbackValue.setText(when {
            sound && vibration -> R.string.profile_on
            sound -> R.string.profile_sound
            vibration -> R.string.profile_vibration
            else -> R.string.profile_off
        })
    }

    private fun chooseAvatar() {
        val user = Store.current ?: return
        val titles = avatarOptions.map { getString(it.second) }
        val items = object : ArrayAdapter<String>(this, android.R.layout.select_dialog_singlechoice, titles) {
            override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View =
                (super.getView(position, convertView, parent) as TextView).apply {
                    val art = avatarOptions[position].third
                    val icon = if (art == 0) null else ContextCompat.getDrawable(this@HomeActivity, art)
                    icon?.setBounds(0, 0, dp(36), dp(36))
                    compoundDrawablePadding = dp(12)
                    typeface = ResourcesCompat.getFont(context, R.font.onest_regular)
                    setCompoundDrawablesRelative(icon, null, null, null)
                }
        }
        dialog().setTitle(R.string.profile_avatar)
            .setSingleChoiceItems(items, avatarOptions.indexOfFirst { it.first == user.avatar }.coerceAtLeast(0)) { box, index ->
                box.dismiss()
                val latest = Store.current ?: return@setSingleChoiceItems
                latest.avatar = avatarOptions[index].first
                Store.save(latest)
                renderProfile(latest)
            }.setNegativeButton(R.string.cancel_label, null).show()
    }

    private fun chooseReminders() {
        val options = arrayOf(getString(R.string.profile_off), getString(R.string.profile_reminder_time))
        dialog().setTitle(R.string.profile_notifications)
            .setSingleChoiceItems(options, if (DailyReminder.enabled(this)) 1 else 0) { box, index ->
                box.dismiss()
                DailyReminder.setEnabled(this, index == 1)
                if (index == 1 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                    android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                renderProfileSettings()
            }
            .setNeutralButton(R.string.profile_system_settings) { _, _ ->
                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                } else {
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.fromParts("package", packageName, null))
                }
                startActivity(intent)
            }
            .setNegativeButton(R.string.cancel_label, null).show()
    }

    private fun chooseFeedback() {
        val keys = arrayOf(PlayFeedback.SOUND, PlayFeedback.VIBRATION)
        val labels = arrayOf(getString(R.string.profile_sound), getString(R.string.profile_vibration))
        dialog().setTitle(R.string.profile_feedback)
            .setMultiChoiceItems(labels, BooleanArray(keys.size) { PlayFeedback.isEnabled(this, keys[it]) }) { _, index, checked ->
                PlayFeedback.setEnabled(this, keys[index], checked)
                renderProfileSettings()
            }.setPositiveButton(R.string.close_label, null).show()
    }

    private fun renderProgress(u: User) {
        val number = NumberFormat.getIntegerInstance(resources.configuration.locales[0])
        fun days(count: Int) = resources.getQuantityString(R.plurals.mq_home_streak_days, count, count)
        findViewById<TextView>(R.id.progress_level).text = number.format(u.totalLevel)
        findViewById<TextView>(R.id.progress_streak).text = days(u.streak)
        findViewById<TextView>(R.id.progress_solved).text = number.format(u.solved)
        findViewById<TextView>(R.id.progress_stars).text = number.format(u.totalStars)
        findViewById<TextView>(R.id.progress_best).text = days(u.bestStreak)
        findViewById<TextView>(R.id.progress_hints).text = number.format(u.hintsUsed)

        val list = findViewById<LinearLayout>(R.id.progress_achievements)
        val achievements = Game.achievementsFor(u)
        val total = achievements.size
        val received = achievements.count { it.unlocked(u) }
        findViewById<TextView>(R.id.progress_achievement_count).text =
            getString(R.string.mq_achievement_count, received, total)
        findViewById<ProgressBar>(R.id.progress_achievement_total).apply {
            max = total
            progress = received
        }
        achievements.forEachIndexed { index, achievement ->
            val row = list.getChildAt(index) ?: layoutInflater.inflate(R.layout.editorial_achievement, list, false)
                .also(list::addView)
            val unlocked = achievement.unlocked(u)
            val ink = color(if (unlocked) R.color.mq_primary else R.color.mq_muted)
            row.findViewById<ImageView>(R.id.achievement_icon).apply {
                setImageResource(achievement.icon)
                tint(ink)
                setBackgroundColor(color(if (unlocked) R.color.mq_selected else R.color.mq_surface))
            }
            row.findViewById<TextView>(R.id.achievement_name).setText(achievement.title)
            row.findViewById<TextView>(R.id.achievement_goal).setText(achievement.desc)
            val status = getString(if (unlocked) R.string.mq_achievement_open else R.string.mq_achievement_locked)
            val target = achievement.target
            val current = if (target == null) 0 else achievement.count(u).coerceIn(0, target)
            row.findViewById<TextView>(R.id.achievement_status).apply {
                setTextColor(ink)
                text = if (target == null) status else getString(R.string.mq_achievement_meter, status, current, target)
            }
            row.findViewById<ProgressBar>(R.id.achievement_progress).apply {
                isVisible = target != null
                if (target != null) {
                    max = target
                    progress = current
                }
            }
        }
    }

    private fun showAccountSecurity() {
        val items = intArrayOf(R.string.change_password, R.string.reset_progress, R.string.delete_account)
        dialog().setTitle(R.string.profile_security).setItems(items.map(::getString).toTypedArray()) { _, which ->
            when (items[which]) {
                R.string.change_password -> changePassword()
                R.string.reset_progress -> resetProgress()
                R.string.delete_account -> deleteAccount()
            }
        }.setNegativeButton(R.string.close_label, null).show()
    }

    private fun changeName() {
        val u = Store.current ?: return
        val f = field(getString(R.string.name_label), TYPE_NAME, u.name)
        dialog().setTitle(getString(R.string.change_name)).setView(form(f))
            .setPositiveButton(getString(R.string.save_label)) { _, _ ->
                val n = f.text.toString().trim()
                if (n.length !in 2..20) { toast(getString(R.string.name_length)); return@setPositiveButton }
                val cur = Store.current ?: return@setPositiveButton
                cur.name = n; Store.save(cur); renderProfile(cur); toast(getString(R.string.name_updated))
            }
            .setNegativeButton(getString(R.string.cancel_label), null).show()
    }

    private fun changePassword() {
        val old = field(getString(R.string.current_password), TYPE_PASSWORD)
        val new = field(getString(R.string.new_password_hint, Store.MIN_NEW_PASSWORD), TYPE_PASSWORD)
        val box = dialog().setTitle(getString(R.string.change_password)).setView(form(old, new))
            .setPositiveButton(R.string.save_label, null)
            .setNegativeButton(getString(R.string.cancel_label), null).show()
        val save = box.getButton(AlertDialog.BUTTON_POSITIVE)
        val cancel = box.getButton(AlertDialog.BUTTON_NEGATIVE)
        save.setOnClickListener {
            val oldPassword = old.text.toString()
            val newPassword = new.text.toString()
            if (newPassword.length !in Store.MIN_NEW_PASSWORD..Store.MAX_NEW_PASSWORD) {
                new.error = getString(R.string.password_length_limit, Store.MIN_NEW_PASSWORD, Store.MAX_NEW_PASSWORD)
                new.requestFocus()
                return@setOnClickListener
            }
            save.isEnabled = false
            cancel.isEnabled = false
            box.setCancelable(false)
            lifecycleScope.launch {
                if (Store.changePassword(oldPassword, newPassword)) {
                    box.dismiss()
                    toast(getString(R.string.password_updated))
                } else {
                    save.isEnabled = true
                    cancel.isEnabled = true
                    box.setCancelable(true)
                    old.error = getString(R.string.old_password_wrong)
                    old.requestFocus()
                }
            }
        }
    }

    private fun resetProgress() {
        dialog().setTitle(getString(R.string.reset_title))
            .setMessage(getString(R.string.reset_body))
            .setPositiveButton(getString(R.string.reset_action)) { _, _ ->
                val o = Store.current ?: return@setPositiveButton
                val fresh = User(name = o.name, email = o.email, passHash = o.passHash,
                    avatar = o.avatar, legacyBadge = o.legacyBadge)
                Store.save(fresh); onResumeContent(fresh); toast(getString(R.string.reset_done))
            }
            .setNegativeButton(getString(R.string.cancel_label), null).show()
    }

    private fun deleteAccount() {
        dialog().setTitle(getString(R.string.delete_title))
            .setMessage(getString(R.string.delete_body))
            .setPositiveButton(getString(R.string.delete_action)) { _, _ ->
                val u = Store.current ?: return@setPositiveButton
                Store.delete(u.email)
                DailyReminder.sync(this)
                goClear<WelcomeActivity>()
            }
            .setNegativeButton(getString(R.string.cancel_label), null).show()
    }
}

// ───────────── Игра ─────────────

class QuestionActivity : QuestActivity() {
    companion object {
        fun start(ctx: Context, cat: Category, level: Int? = null) {
            val intent = Intent(ctx, QuestionActivity::class.java).putExtra("cat", cat.key)
            level?.let { intent.putExtra("level", it) }
            ctx.startActivity(intent)
        }
    }

    private lateinit var round: SavedRound
    private lateinit var owner: String
    private lateinit var puzzles: List<Puzzle>
    private lateinit var answer: EditText
    private val feedback = PlayFeedback()
    private var lastAction: Long? = null
    private var leaving = false
    private var prompt: AlertDialog? = null
    private val daily get() = round.category == Category.DAILY

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val u = Store.current ?: run { goClear<WelcomeActivity>(); finish(); return }
        val category = intent.getStringExtra("cat")?.let(Category::fromStored)
            ?: return finish()
        val day = Game.today()
        if (category == Category.DAILY && Game.dailyDone(u)) return finish()
        val requested = intent.getIntExtra("level", 0)
        val level = if (category == Category.DAILY) 1 else if (requested > 0) requested else u.currentLevel(category)
        if (category != Category.DAILY && level > u.currentLevel(category)) return finish()
        val savedId = savedInstanceState?.getString("round")
        val existing = u.round
        if (savedId != null && savedId != existing?.id) return finish()
        val resume = existing?.takeIf {
            it.category == category && (requested == 0 || it.level == level) &&
                (category != Category.DAILY || it.day == day)
        }
        if (savedId != null && resume == null) return finish()
        round = resume ?: SavedRound(category, level, day, category != Category.DAILY && level <= u.passed(category))
        val bank = PuzzleBank.forLanguage(resources.configuration.locales[0].language == "en")
        puzzles = if (daily) listOf(bank.daily(round.day)) else bank.level(category, round.level)
        if (round.index !in puzzles.indices) return finish()
        owner = u.email
        val categoryChanged = category != Category.DAILY && u.lastCategory != category
        if (categoryChanged) u.lastCategory = category
        if (resume == null || categoryChanged) {
            u.round = round
            Store.save(u)
        }

        setContentView(R.layout.activity_question)
        answer = findViewById(R.id.etAnswer)
        answer.isSaveEnabled = false
        answer.filters = answer.filters + InputFilter.LengthFilter(Answers.MAX_INPUT_LENGTH)
        findViewById<View>(R.id.btnBack).setOnClickListener { pause() }
        findViewById<View>(R.id.btnPause).setOnClickListener { pause() }
        onBackPressedDispatcher.addCallback(this) { pause() }
        findViewById<View>(R.id.btnHint).setOnClickListener { hint() }
        findViewById<View>(R.id.btnSkip).setOnClickListener { skip() }
        findViewById<View>(R.id.btnAnswer).setOnClickListener { submit() }
        answer.setOnEditorActionListener { _, action, event ->
            if (action == EditorInfo.IME_ACTION_DONE || event?.keyCode == android.view.KeyEvent.KEYCODE_ENTER) {
                if (event == null || (event.action == android.view.KeyEvent.ACTION_UP && event.repeatCount == 0)) submit()
                true
            } else false
        }
        bind(u)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::round.isInitialized) outState.putString("round", round.id)
    }

    override fun onPause() {
        super.onPause()
        saveDraft()
    }

    override fun onDestroy() {
        feedback.close()
        super.onDestroy()
    }

    private fun saveDraft() {
        if (leaving || !::answer.isInitialized || round.draft == answer.text.toString()) return
        val u = activeUser() ?: return
        round.draft = answer.text.toString()
        persist(u)
    }

    private fun activeUser(): User? = Store.current?.takeIf {
        it.email == owner && it.round?.id == round.id
    }

    private fun persist(u: User) {
        u.round = round
        Store.save(u)
    }

    private fun pause() {
        if (leaving) return
        saveDraft()
        leaving = true
        toast(getString(R.string.mq_paused))
        finish()
    }

    private fun readyUser(): User? {
        if (leaving || prompt?.isShowing == true || round.index !in puzzles.indices) return null
        val u = activeUser() ?: run { finish(); return null }
        if (daily && round.day != Game.today()) { finish(); return null }
        return u
    }

    private fun acceptAction(): Boolean {
        val now = android.os.SystemClock.elapsedRealtime()
        if (lastAction?.let { now - it < 450 } == true) return false
        lastAction = now
        return true
    }

    private fun requireLife(u: User): Boolean {
        if (round.practice) return true
        if (Game.refreshLives(u)) persist(u)
        if (u.lives > 0) {
            updateHearts(u)
            return true
        }
        prompt = dialog().setTitle(R.string.no_lives)
            .setMessage(getString(R.string.no_lives_body, Game.formatMs(Game.msToNextLife(u))))
            .setNegativeButton(R.string.mq_pause) { _, _ -> pause() }
            .setPositiveButton(R.string.ok_label, null).show()
        return false
    }

    private fun bind(u: User) {
        val question = puzzles[round.index]
        val revealed = round.attempts >= 2
        findViewById<TextView>(R.id.tvLevel).text = if (daily) getString(R.string.daily_title)
            else getString(R.string.round_progress, round.level, round.index + 1, puzzles.size)
        findViewById<ProgressBar>(R.id.progress).apply { max = puzzles.size; progress = round.index + 1 }
        findViewById<TextView>(R.id.tvCategory).setText(round.category.title)
        findViewById<TextView>(R.id.tvReward).text = if (round.practice) getString(R.string.mq_practice)
            else resources.getQuantityString(R.plurals.mq_home_stars, reward(), reward())
        findViewById<TextView>(R.id.tvQuestion).text = question.text
        findViewById<TextView>(R.id.tvHint).apply {
            text = if (revealed) getString(R.string.answer_reveal, question.mainAnswer) else question.hint
            isVisible = revealed || round.hint
        }
        findViewById<View>(R.id.answerGuide).isVisible = !question.numeric && !revealed
        answer.inputType = if (question.numeric)
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
        else InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        answer.typeface = ResourcesCompat.getFont(this, R.font.onest_regular)
        answer.isEnabled = !revealed
        if (answer.text.toString() != round.draft) answer.setText(round.draft)
        findViewById<TextView>(R.id.btnAnswer).setText(if (revealed) R.string.next_label else R.string.t_otvetit)
        findViewById<View>(R.id.btnSkip).isVisible = !revealed
        findViewById<TextView>(R.id.btnHint).apply {
            isVisible = !revealed
            isEnabled = !round.hint
            text = getString(R.string.mq_hint_action, if (round.practice) 0 else Game.HINT_COST)
        }
        updateHearts(u)
    }

    private fun reward() = if (daily) Game.DAILY_REWARD else Game.REWARD

    private fun updateHearts(u: User) {
        val unlimited = round.practice
        listOf(R.id.heart1, R.id.heart2, R.id.heart3).forEachIndexed { index, id ->
            findViewById<ImageView>(id).tint(color(if (unlimited || index < u.lives) R.color.mq_error else R.color.mq_muted))
        }
        findViewById<TextView>(R.id.round_lives).text = if (unlimited) getString(R.string.mq_unlimited_lives)
            else resources.getQuantityString(R.plurals.mq_home_lives, u.lives, u.lives)
    }

    private fun submit() {
        val u = readyUser() ?: return
        if (round.attempts >= 2) {
            if (acceptAction()) advance(u)
            return
        }
        val input = answer.text.toString()
        if (input.isBlank()) { toast(getString(R.string.enter_answer)); return }
        if (!requireLife(u) || !acceptAction()) return
        val correct = Answers.isCorrect(input, puzzles[round.index])
        feedback.answer(findViewById(R.id.btnAnswer), correct)
        if (correct) {
            round.correct++
            if (!round.practice) {
                val gained = reward()
                u.stars += gained
                u.totalStars += gained
                u.solved++
                round.earned += gained
                toast(getString(R.string.correct_reward, gained))
            }
            advance(u)
        } else {
            round.attempts++
            round.mistakes++
            round.draft = input
            if (!round.practice) Game.loseLife(u)
            persist(u)
            if (round.attempts >= 2) bind(u)
            else {
                updateHearts(u)
                toast(getString(R.string.try_again) + if (round.practice) "" else getString(R.string.remaining_lives, u.lives))
            }
        }
    }

    private fun hint() {
        val u = readyUser() ?: return
        if (round.hint || round.attempts >= 2 || !requireLife(u)) return
        if (!round.practice) {
            if (u.stars < Game.HINT_COST) { toast(getString(R.string.hint_funds)); return }
            u.stars -= Game.HINT_COST
            u.hintsUsed++
        }
        round.hint = true
        round.draft = answer.text.toString()
        persist(u)
        bind(u)
    }

    private fun skip() {
        val u = readyUser() ?: return
        if (round.attempts >= 2 || !acceptAction()) return
        if (daily) {
            prompt = dialog().setTitle(R.string.mq_skip_daily)
                .setMessage(R.string.mq_skip_daily_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.mq_skip) { _, _ ->
                    activeUser()?.takeIf { round.day == Game.today() }?.let {
                        round.skipped++
                        advance(it)
                    }
                }.show()
        } else {
            round.skipped++
            advance(u)
        }
    }

    private fun advance(u: User) {
        round.advance()
        if (round.index in puzzles.indices) {
            persist(u)
            bind(u)
            return
        }
        leaving = true
        val passed = round.correct >= if (daily) 1 else Game.PASS_SCORE
        if (daily) {
            u.dailyDoneDay = round.day
            if (passed) u.dailyCount++
        } else if (passed && !round.practice) {
            u.levels[round.category.key] = round.level
            u.stars += Game.LEVEL_BONUS
            u.totalStars += Game.LEVEL_BONUS
            round.earned += Game.LEVEL_BONUS
            if (round.mistakes == 0 && round.skipped == 0) u.perfectLevels++
        }
        u.round = null
        Store.save(u)
        if (daily) DailyReminder.sync(this)
        ResultActivity.start(this, round, puzzles.size, passed)
        finish()
    }
}

class ResultActivity : QuestActivity() {
    companion object {
        fun start(context: Context, round: SavedRound, total: Int, passed: Boolean) =
            context.startActivity(Intent(context, ResultActivity::class.java)
                .putExtra("cat", round.category.key).putExtra("level", round.level)
                .putExtra("correct", round.correct).putExtra("total", total)
                .putExtra("mistakes", round.mistakes).putExtra("earned", round.earned)
                .putExtra("skipped", round.skipped).putExtra("passed", passed))
    }

    private var leaving = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Store.current == null) { goClear<WelcomeActivity>(); finish(); return }
        val cat = intent.getStringExtra("cat")?.let(Category::fromStored) ?: return finish()
        val daily = cat == Category.DAILY
        val level = intent.getIntExtra("level", 1)
        val correct = intent.getIntExtra("correct", 0)
        val total = intent.getIntExtra("total", Game.QUESTIONS_PER_LEVEL)
        val passed = intent.getBooleanExtra("passed", false)
        setContentView(R.layout.activity_result)
        findViewById<TextView>(R.id.tvLevelTitle).text = if (daily) getString(R.string.daily_title)
            else getString(R.string.category_level, getString(cat.title), level)
        findViewById<TextView>(R.id.tvResultTitle).setText(when {
            daily && passed -> R.string.mq_daily_solved
            daily -> R.string.mq_daily_closed
            passed -> R.string.level_passed
            else -> R.string.level_failed
        })
        findViewById<TextView>(R.id.tvCorrect).text = if (daily || passed) getString(R.string.score, correct, total)
            else getString(R.string.score_required, correct, total, Game.PASS_SCORE)
        findViewById<TextView>(R.id.tvStarsEarned).text = "+${intent.getIntExtra("earned", 0)}"
        findViewById<TextView>(R.id.tvMistakes).text = intent.getIntExtra("mistakes", 0).toString()
        findViewById<TextView>(R.id.tvSkipped).text = getString(R.string.mq_skipped, intent.getIntExtra("skipped", 0))
        findViewById<ImageView>(R.id.ivTrophy).tint(color(if (passed) R.color.mq_primary else R.color.mq_muted))

        fun play(playLevel: Int) {
            if (leaving) return
            leaving = true
            QuestionActivity.start(this, cat, playLevel)
            finish()
        }
        findViewById<View>(R.id.btnNext).apply {
            isVisible = !daily && passed
            setOnClickListener { play(level + 1) }
        }
        findViewById<View>(R.id.btnRepeat).apply {
            isVisible = !daily
            setOnClickListener { play(level) }
        }
        findViewById<View>(R.id.btnMenu).setOnClickListener {
            if (!leaving) {
                leaving = true
                HomeActivity.openHome(this)
                finish()
            }
        }
    }
}
