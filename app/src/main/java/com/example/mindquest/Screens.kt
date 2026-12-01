package com.example.mindquest

import android.animation.ObjectAnimator
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Paint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.util.Patterns
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Date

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

private fun Context.formatDate(ms: Long): String =
    java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM, resources.configuration.locales[0]).format(Date(ms))

private fun Context.field(hint: String, type: Int, value: String = "") = EditText(this).apply {
    this.hint = hint
    inputType = type
    setText(value)
    setSingleLine()
    setTextColor(color(R.color.ink))
    setHintTextColor(color(R.color.text_muted))
}

private fun Context.form(vararg views: View): View = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(dp(24), dp(8), dp(24), 0)
    views.forEach { addView(it) }
}

private val TYPE_EMAIL = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
private val TYPE_PASSWORD = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
private val TYPE_NAME = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PERSON_NAME or InputType.TYPE_TEXT_FLAG_CAP_WORDS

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
        val etPass = findViewById<EditText>(R.id.etPassword)

        findViewById<TextView>(R.id.tvForgot).apply { underline(); setOnClickListener { forgot(etEmail.text.toString()) } }
        findViewById<TextView>(R.id.tvRegister).apply { underline(); setOnClickListener { go<RegisterActivity>(); finish() } }
        findViewById<TextView>(R.id.btnLogin).setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass = etPass.text.toString()
            when {
                !validEmail(email) -> etEmail.error = getString(R.string.email_invalid)
                pass.isEmpty() -> etPass.error = getString(R.string.password_required)
                Store.find(email) == null -> etEmail.error = getString(R.string.account_missing)
                !Store.login(email, pass) -> etPass.error = getString(R.string.password_incorrect)
                else -> {
                    toast(getString(R.string.welcome_back, Store.current?.name))
                    goClear<HomeActivity>()
                }
            }
        }
    }

    private fun forgot(prefill: String) {
        val email = field(getString(R.string.email_label), TYPE_EMAIL, prefill.trim())
        val pass = field(getString(R.string.new_password_hint), TYPE_PASSWORD)
        dialog().setTitle(getString(R.string.recover_password))
            .setView(form(email, pass))
            .setPositiveButton(getString(R.string.save_label)) { _, _ ->
                val e = email.text.toString().trim(); val p = pass.text.toString()
                when {
                    !validEmail(e) -> toast(getString(R.string.bad_email))
                    p.length < 6 -> toast(getString(R.string.short_password))
                    Store.resetPassword(e, p) -> toast(getString(R.string.password_updated_login))
                    else -> toast(getString(R.string.email_not_found))
                }
            }
            .setNegativeButton(getString(R.string.cancel_label), null)
            .show()
    }
}

// ───────────── Регистрация ─────────────

class RegisterActivity : QuestActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPass = findViewById<EditText>(R.id.etPassword)

        findViewById<TextView>(R.id.tvLogin).apply { underline(); setOnClickListener { go<LoginActivity>(); finish() } }
        findViewById<TextView>(R.id.btnRegister).setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val pass = etPass.text.toString()
            when {
                name.length < 2 -> etName.error = getString(R.string.name_min)
                name.length > 20 -> etName.error = getString(R.string.name_max)
                !validEmail(email) -> etEmail.error = getString(R.string.email_invalid)
                pass.length < 6 -> etPass.error = getString(R.string.password_min)
                else -> {
                    val err = Store.register(name, email, pass)
                    if (err != null) etEmail.error = getString(err)
                    else { toast(getString(R.string.account_created)); goClear<HomeActivity>() }
                }
            }
        }
    }
}

// ───────────── Главная ─────────────

class HomeActivity : QuestActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Store.current == null) { goClear<WelcomeActivity>(); finish(); return }
        setContentView(R.layout.activity_home)

        findViewById<TextView>(R.id.btnPlay).setOnClickListener {
            val u = Store.current ?: return@setOnClickListener
            QuestionActivity.start(this, if (Game.dailyDone(u)) Category.RIDDLES else Category.DAILY)
        }
        findViewById<View>(R.id.cardRiddles).setOnClickListener { QuestionActivity.start(this, Category.RIDDLES) }
        findViewById<View>(R.id.cardLogic).setOnClickListener { QuestionActivity.start(this, Category.LOGIC) }
        findViewById<View>(R.id.cardMath).setOnClickListener { QuestionActivity.start(this, Category.MATH) }
        findViewById<View>(R.id.cardPremium).setOnClickListener {
            if (Store.current?.isPremium == true) QuestionActivity.start(this, Category.PREMIUM)
            else go<PremiumActivity>()
        }
        findViewById<View>(R.id.headerGreeting).setOnClickListener { go<ProfileActivity>() }
        findViewById<View>(R.id.tvLives).setOnClickListener {
            val u = Store.current ?: return@setOnClickListener
            when {
                u.isPremium -> toast(getString(R.string.unlimited_lives))
                u.lives >= Game.MAX_LIVES -> toast(getString(R.string.lives_full))
                else -> toast(getString(R.string.next_life, Game.formatMs(Game.msToNextLife(u))))
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val u = Store.current ?: return
        Game.refreshLives(u)
        Game.touchStreak(u)
        Store.save(u)

        findViewById<TextView>(R.id.tvGreeting).text = getString(R.string.t_privet_format, u.name)
        findViewById<TextView>(R.id.tvLives).text = if (u.isPremium) "∞" else u.lives.toString()
        findViewById<TextView>(R.id.tvStars).text = u.stars.toString()

        val done = Game.dailyDone(u)
        findViewById<TextView>(R.id.btnPlay).setText(if (done) R.string.play_riddles else R.string.play_daily)
        findViewById<TextView>(R.id.tvDailyTitle).text = if (done) getString(R.string.daily_complete) else getString(R.string.daily_title)
        findViewById<TextView>(R.id.tvDailySub).text =
            if (done) getString(R.string.daily_tomorrow) else getString(R.string.daily_reward)

        findViewById<TextView>(R.id.tvRiddlesLvl).text = getString(R.string.level_number, u.currentLevel(Category.RIDDLES))
        findViewById<TextView>(R.id.tvLogicLvl).text = getString(R.string.level_number, u.currentLevel(Category.LOGIC))
        findViewById<TextView>(R.id.tvMathLvl).text = getString(R.string.level_number, u.currentLevel(Category.MATH))

        val card = findViewById<View>(R.id.cardPremium)
        val icon = findViewById<ImageView>(R.id.ivPremiumIcon)
        val title = findViewById<TextView>(R.id.tvPremiumTitle)
        val lvl = findViewById<TextView>(R.id.tvPremiumLvl)
        if (u.isPremium) {
            card.setBackgroundResource(R.drawable.bg_card)
            icon.setImageResource(R.drawable.ic_crown); icon.tint(color(R.color.yellow))
            title.text = getString(R.string.exclusive_label); title.setTextColor(color(R.color.ink))
            lvl.text = getString(R.string.level_number, u.currentLevel(Category.PREMIUM))
        } else {
            card.setBackgroundResource(R.drawable.bg_card_locked)
            icon.setImageResource(R.drawable.ic_lock); icon.tint(color(R.color.text_muted))
            title.text = getString(R.string.t_premium); title.setTextColor(color(R.color.text_muted))
            lvl.text = getString(R.string.unlock_label)
        }
    }
}

// ───────────── Профиль ─────────────

class ProfileActivity : QuestActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Store.current == null) { goClear<WelcomeActivity>(); finish(); return }
        setContentView(R.layout.activity_profile)
        findViewById<View>(R.id.rowPremium).setOnClickListener { go<PremiumActivity>() }
        findViewById<View>(R.id.rowAchievements).setOnClickListener { showAchievements() }
        findViewById<View>(R.id.rowSettings).setOnClickListener { showSettings() }
        findViewById<TextView>(R.id.tvLogout).setOnClickListener {
            dialog().setTitle(getString(R.string.logout_title))
                .setMessage(getString(R.string.logout_body))
                .setPositiveButton(getString(R.string.logout_action)) { _, _ -> Store.logout(); goClear<WelcomeActivity>() }
                .setNegativeButton(getString(R.string.cancel_label), null).show()
        }
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        val u = Store.current ?: return
        findViewById<TextView>(R.id.tvAvatar).text = u.name.take(1).uppercase()
        findViewById<TextView>(R.id.tvName).text = u.name
        findViewById<TextView>(R.id.tvEmail).text = u.email
        findViewById<TextView>(R.id.tvLevelValue).text = u.totalLevel.toString()
        findViewById<TextView>(R.id.tvStarsValue).text = u.stars.toString()
        findViewById<TextView>(R.id.tvStreakValue).text = u.streak.toString()
        val unlocked = Game.achievements.count { it.unlocked(u) }
        findViewById<TextView>(R.id.tvAchCount).text = "$unlocked/${Game.achievements.size}"
        findViewById<TextView>(R.id.tvPremiumStatus).text =
            if (u.isPremium) getString(R.string.valid_until, formatDate(u.premiumUntil)) else getString(R.string.inactive)
    }

    private fun showAchievements() {
        val u = Store.current ?: return
        val text = Game.achievements.joinToString("\n\n") {
            (if (it.unlocked(u)) "✅ " else "🔒 ") + getString(it.title) + "\n" + getString(it.desc)
        }
        val stats = getString(R.string.stats_totals, u.solved, u.totalStars) +
            getString(R.string.stats_streak, u.bestStreak, u.hintsUsed)
        dialog().setTitle(getString(R.string.achievements_label)).setMessage(text + stats).setPositiveButton(getString(R.string.ok_label), null).show()
    }

    private fun showSettings() {
        val items = arrayOf(R.string.display_settings, R.string.change_name, R.string.change_password, R.string.reset_progress, R.string.delete_account)
            .map { getString(it) }.toTypedArray()
        dialog().setTitle(getString(R.string.settings_label)).setItems(items) { _, which ->
            when (which) {
                0 -> showDisplaySettings()
                1 -> changeName()
                2 -> changePassword()
                3 -> resetProgress()
                4 -> deleteAccount()
            }
        }.show()
    }

    private fun changeName() {
        val u = Store.current ?: return
        val f = field(getString(R.string.name_label), TYPE_NAME, u.name)
        dialog().setTitle(getString(R.string.change_name)).setView(form(f))
            .setPositiveButton(getString(R.string.save_label)) { _, _ ->
                val n = f.text.toString().trim()
                if (n.length !in 2..20) { toast(getString(R.string.name_length)); return@setPositiveButton }
                val cur = Store.current ?: return@setPositiveButton
                cur.name = n; Store.save(cur); refresh(); toast(getString(R.string.name_updated))
            }
            .setNegativeButton(getString(R.string.cancel_label), null).show()
    }

    private fun changePassword() {
        val old = field(getString(R.string.current_password), TYPE_PASSWORD)
        val new = field(getString(R.string.new_password_hint), TYPE_PASSWORD)
        dialog().setTitle(getString(R.string.change_password)).setView(form(old, new))
            .setPositiveButton(getString(R.string.save_label)) { _, _ ->
                val u = Store.current ?: return@setPositiveButton
                when {
                    u.passHash != Store.hash(u.email, old.text.toString()) -> toast(getString(R.string.old_password_wrong))
                    new.text.length < 6 -> toast(getString(R.string.new_password_short))
                    else -> { Store.resetPassword(u.email, new.text.toString()); toast(getString(R.string.password_updated)) }
                }
            }
            .setNegativeButton(getString(R.string.cancel_label), null).show()
    }

    private fun resetProgress() {
        dialog().setTitle(getString(R.string.reset_title))
            .setMessage(getString(R.string.reset_body))
            .setPositiveButton(getString(R.string.reset_action)) { _, _ ->
                val o = Store.current ?: return@setPositiveButton
                val fresh = User(name = o.name, email = o.email, passHash = o.passHash,
                    premiumUntil = o.premiumUntil, premiumPlan = o.premiumPlan)
                Store.save(fresh); refresh(); toast(getString(R.string.reset_done))
            }
            .setNegativeButton(getString(R.string.cancel_label), null).show()
    }

    private fun deleteAccount() {
        dialog().setTitle(getString(R.string.delete_title))
            .setMessage(getString(R.string.delete_body))
            .setPositiveButton(getString(R.string.delete_action)) { _, _ ->
                val u = Store.current ?: return@setPositiveButton
                Store.delete(u.email); goClear<WelcomeActivity>()
            }
            .setNegativeButton(getString(R.string.cancel_label), null).show()
    }
}

// ───────────── Премиум ─────────────

class PremiumActivity : QuestActivity() {
    private lateinit var btnSubscribe: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Store.current == null) { goClear<WelcomeActivity>(); finish(); return }
        setContentView(R.layout.activity_premium)
        btnSubscribe = findViewById(R.id.btnSubscribe)
        btnSubscribe.setOnClickListener {
            if (Store.current?.isPremium == true) manage() else choosePlan()
        }
        findViewById<TextView>(R.id.tvHaveSub).apply { underline(); setOnClickListener { restore() } }
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        val u = Store.current ?: return
        val plan = Plan.byId(u.premiumPlan)
        if (u.isPremium) {
            btnSubscribe.text = getString(R.string.subscription_active, formatDate(u.premiumUntil))
            findViewById<TextView>(R.id.tvPrice).text = "${(plan ?: Plan.MONTH).price} ₽"
            findViewById<TextView>(R.id.tvPeriod).text = if (plan == Plan.YEAR) getString(R.string.per_year) else getString(R.string.per_month)
        } else {
            btnSubscribe.text = getString(R.string.t_oformit_podpisku)
            findViewById<TextView>(R.id.tvPrice).text = getString(R.string.t_299)
            findViewById<TextView>(R.id.tvPeriod).text = getString(R.string.t_mesyac)
        }
    }

    private fun choosePlan() {
        var selected = 0
        val plans = Plan.values()
        val titles = arrayOf(
            getString(R.string.plan_month_price, Plan.MONTH.price),
            getString(R.string.plan_year_price, Plan.YEAR.price),
        )
        dialog().setTitle(getString(R.string.choose_plan))
            .setSingleChoiceItems(titles, 0) { _, w -> selected = w }
            .setPositiveButton(getString(R.string.continue_label)) { _, _ -> confirm(plans[selected]) }
            .setNegativeButton(getString(R.string.cancel_label), null)
            .show()
    }

    private fun confirm(plan: Plan) {
        val u = Store.current ?: return
        dialog().setTitle(getString(R.string.confirm_payment))
            .setMessage(getString(R.string.payment_details, getString(plan.title), plan.price, plan.days, u.email))
            .setPositiveButton(getString(R.string.pay_amount, plan.price)) { _, _ -> pay(plan) }
            .setNegativeButton(getString(R.string.cancel_label), null)
            .show()
    }

    private fun pay(plan: Plan) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(24))
            addView(ProgressBar(this@PremiumActivity))
            addView(TextView(this@PremiumActivity).apply {
                text = getString(R.string.processing); textSize = 16f
                setTextColor(color(R.color.ink)); setPadding(dp(16), 0, 0, 0)
            })
        }
        val progress: AlertDialog = dialog().setView(box).setCancelable(false).show()
        // Имитация оплаты: через 1,5 секунды подписка активируется
        Handler(Looper.getMainLooper()).postDelayed({
            if (isFinishing || isDestroyed) return@postDelayed
            progress.dismiss()
            val u = Store.current ?: return@postDelayed
            Premium.activate(u, plan); Store.save(u)
            refresh()
            dialog().setTitle(getString(R.string.premium_activated))
                .setMessage(getString(R.string.thanks_purchase, formatDate(u.premiumUntil)) +
                    getString(R.string.premium_benefits))
                .setPositiveButton(getString(R.string.great), null)
                .show()
        }, 1500)
    }

    private fun manage() {
        val u = Store.current ?: return
        val plan = Plan.byId(u.premiumPlan) ?: Plan.MONTH
        dialog().setTitle(getString(R.string.your_subscription))
            .setMessage(getString(R.string.plan_details, getString(plan.title), plan.price, formatDate(u.premiumUntil)))
            .setPositiveButton(getString(R.string.renew)) { _, _ -> choosePlan() }
            .setNegativeButton(getString(R.string.cancel_subscription)) { _, _ -> cancelSub() }
            .setNeutralButton(getString(R.string.close_label), null)
            .show()
    }

    private fun cancelSub() {
        dialog().setTitle(getString(R.string.cancel_premium))
            .setMessage(getString(R.string.lose_access))
            .setPositiveButton(getString(R.string.cancel_subscription)) { _, _ ->
                val u = Store.current ?: return@setPositiveButton
                Premium.cancel(u); Store.save(u); refresh(); toast(getString(R.string.cancelled))
            }
            .setNegativeButton(getString(R.string.keep_label), null).show()
    }

    private fun restore() {
        val u = Store.current ?: return
        if (u.isPremium) toast(getString(R.string.active_until, formatDate(u.premiumUntil)))
        else dialog().setTitle(getString(R.string.sub_missing))
            .setMessage(getString(R.string.sub_missing_body, u.email))
            .setPositiveButton(getString(R.string.subscribe)) { _, _ -> choosePlan() }
            .setNegativeButton(getString(R.string.close_label), null).show()
    }
}

// ───────────── Игра ─────────────

class QuestionActivity : QuestActivity() {
    companion object {
        private const val EXTRA_CAT = "cat"
        fun start(ctx: Context, cat: Category) =
            ctx.startActivity(Intent(ctx, QuestionActivity::class.java).putExtra(EXTRA_CAT, cat.name))
    }

    private lateinit var cat: Category
    private lateinit var puzzles: List<Puzzle>
    private var level = 1
    private var index = 0
    private var correct = 0
    private var mistakes = 0
    private var earned = 0
    private var attempts = 0
    private var hintShown = false

    private lateinit var tvQuestion: TextView
    private lateinit var tvHint: TextView
    private lateinit var etAnswer: EditText
    private lateinit var hearts: List<ImageView>

    private val isDaily get() = cat == Category.DAILY

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val u = Store.current ?: run { goClear<WelcomeActivity>(); finish(); return }
        cat = runCatching { Category.valueOf(intent.getStringExtra(EXTRA_CAT) ?: "") }.getOrDefault(Category.RIDDLES)
        if (cat == Category.PREMIUM && !u.isPremium) { go<PremiumActivity>(); finish(); return }
        if (isDaily && Game.dailyDone(u)) cat = Category.RIDDLES

        setContentView(R.layout.activity_question)
        tvQuestion = findViewById(R.id.tvQuestion)
        tvHint = findViewById(R.id.tvHint)
        etAnswer = findViewById(R.id.etAnswer)
        hearts = listOf(findViewById(R.id.heart1), findViewById(R.id.heart2), findViewById(R.id.heart3))

        level = savedInstanceState?.getInt("level") ?: if (isDaily) 1 else u.currentLevel(cat)
        puzzles = PuzzleBank.forLanguage(resources.configuration.locales[0].language == "en").level(cat, level)
        savedInstanceState?.let {
            index = it.getInt("index"); correct = it.getInt("correct"); mistakes = it.getInt("mistakes")
            earned = it.getInt("earned"); attempts = it.getInt("attempts"); hintShown = it.getBoolean("hint")
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { confirmExit() }
        onBackPressedDispatcher.addCallback(this) { confirmExit() }
        findViewById<TextView>(R.id.btnAnswer).setOnClickListener { submit() }
        etAnswer.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) { submit(); true } else false
        }
        findViewById<View>(R.id.btnHint).setOnClickListener { useHint() }
        findViewById<TextView>(R.id.tvHintCost).text = "-${Game.HINT_COST}"

        bind(keepState = savedInstanceState != null)
    }

    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        out.putInt("level", level); out.putInt("index", index); out.putInt("correct", correct)
        out.putInt("mistakes", mistakes); out.putInt("earned", earned); out.putInt("attempts", attempts)
        out.putBoolean("hint", hintShown)
    }

    private fun bind(keepState: Boolean = false) {
        val q = puzzles[index]
        if (!keepState) { attempts = 0; hintShown = false; etAnswer.setText("") }

        findViewById<TextView>(R.id.tvLevel).text =
            if (isDaily) getString(R.string.daily_title) else getString(R.string.round_progress, level, index + 1, puzzles.size)
        findViewById<ProgressBar>(R.id.progress).apply { max = puzzles.size; progress = index + 1 }
        findViewById<TextView>(R.id.tvCategory).text = getString(cat.title)
        findViewById<TextView>(R.id.tvReward).text = "+${reward()}"
        findViewById<ImageView>(R.id.ivCategory).apply {
            val (icon, tintColor) = when (cat) {
                Category.LOGIC -> R.drawable.ic_puzzle to R.color.primary
                Category.MATH -> R.drawable.ic_calculator to R.color.green
                Category.PREMIUM -> R.drawable.ic_crown to R.color.yellow
                else -> R.drawable.ic_bulb to R.color.yellow
            }
            setImageResource(icon); tint(color(tintColor))
        }

        tvQuestion.text = q.text
        tvQuestion.textSize = when {
            q.text.length > 140 -> 17f
            q.text.length > 80 -> 20f
            else -> 24f
        }
        tvHint.text = q.hint
        findViewById<View>(R.id.answerGuide).visibility = if (q.numeric) View.GONE else View.VISIBLE
        tvHint.visibility = if (hintShown) View.VISIBLE else View.GONE
        etAnswer.inputType = if (q.numeric)
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
        else InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        updateHearts()

        val u = Store.current
        if (u != null && !u.isPremium) {
            Game.refreshLives(u); Store.save(u)
            if (u.lives <= 0) showNoLives()
        }
    }

    private fun reward() = if (isDaily) Game.DAILY_REWARD else Game.REWARD

    private fun updateHearts() {
        val u = Store.current ?: return
        hearts.forEachIndexed { i, h ->
            h.tint(color(if (u.isPremium || i < u.lives) R.color.heart else R.color.text_muted))
        }
    }

    private fun submit() {
        val input = etAnswer.text.toString()
        if (input.isBlank()) { toast(getString(R.string.enter_answer)); return }
        val u = Store.current ?: return
        if (!u.isPremium) {
            Game.refreshLives(u)
            if (u.lives <= 0) { Store.save(u); showNoLives(); return }
        }
        if (Answers.isCorrect(input, puzzles[index])) onCorrect(u) else onWrong(u)
    }

    private fun onCorrect(u: User) {
        val r = reward()
        u.stars += r; u.totalStars += r; u.solved++
        Store.save(u)
        correct++; earned += r
        toast(getString(R.string.correct_reward, r))
        next()
    }

    private fun onWrong(u: User) {
        attempts++; mistakes++
        if (!u.isPremium) {
            if (u.lives >= Game.MAX_LIVES) u.livesTs = System.currentTimeMillis()
            u.lives = maxOf(0, u.lives - 1)
        }
        Store.save(u)
        updateHearts()
        ObjectAnimator.ofFloat(tvQuestion, "translationX", 0f, 24f, -24f, 16f, -16f, 0f).setDuration(400).start()

        when {
            attempts >= 2 -> revealAnswer()
            !u.isPremium && u.lives <= 0 -> showNoLives()
            else -> toast(getString(R.string.try_again) + if (u.isPremium) "" else getString(R.string.remaining_lives, u.lives))
        }
    }

    private fun revealAnswer() {
        dialog().setTitle(getString(R.string.wrong_title))
            .setMessage(getString(R.string.answer_reveal, puzzles[index].mainAnswer))
            .setCancelable(false)
            .setPositiveButton(getString(R.string.next_label)) { _, _ -> next() }
            .show()
    }

    private fun useHint() {
        if (hintShown) { toast(getString(R.string.hint_open)); return }
        val u = Store.current ?: return
        if (u.stars < Game.HINT_COST) { toast(getString(R.string.hint_funds)); return }
        u.stars -= Game.HINT_COST; u.hintsUsed++
        Store.save(u)
        hintShown = true
        tvHint.visibility = View.VISIBLE
        toast("-${Game.HINT_COST} ⭐")
    }

    private fun next() {
        index++
        if (index < puzzles.size) { bind(); return }
        if (isDaily) finishDaily() else finishLevel()
    }

    private fun finishDaily() {
        val u = Store.current ?: return finish()
        u.dailyDoneDay = Game.today()
        if (correct > 0) u.dailyCount++
        Store.save(u)
        dialog().setTitle(if (correct > 0) getString(R.string.daily_won) else getString(R.string.daily_finished))
            .setMessage(if (correct > 0) getString(R.string.daily_winnings, earned)
                        else getString(R.string.daily_finished_body))
            .setCancelable(false)
            .setPositiveButton(getString(R.string.menu_label)) { _, _ -> finish() }
            .show()
    }

    private fun finishLevel() {
        val u = Store.current ?: return finish()
        val passed = correct >= Game.PASS_SCORE
        if (passed) {
            u.levels[cat.key] = level
            u.stars += Game.LEVEL_BONUS; u.totalStars += Game.LEVEL_BONUS
            earned += Game.LEVEL_BONUS
            if (mistakes == 0) u.perfectLevels++
        }
        Store.save(u)
        ResultActivity.start(this, cat, level, correct, puzzles.size, mistakes, earned, passed)
        finish()
    }

    private fun showNoLives() {
        val u = Store.current ?: return
        dialog().setTitle(getString(R.string.no_lives))
            .setMessage(getString(R.string.no_lives_body, Game.formatMs(Game.msToNextLife(u))))
            .setCancelable(false)
            .setPositiveButton(getString(R.string.premium_label)) { _, _ -> go<PremiumActivity>(); finish() }
            .setNegativeButton(getString(R.string.menu_label)) { _, _ -> finish() }
            .show()
    }

    private fun confirmExit() {
        if (isDaily || (index == 0 && attempts == 0)) { finish(); return }
        dialog().setTitle(getString(R.string.leave_level))
            .setMessage(getString(R.string.leave_body))
            .setPositiveButton(getString(R.string.logout_action)) { _, _ -> finish() }
            .setNegativeButton(getString(R.string.keep_playing), null)
            .show()
    }
}

// ───────────── Результат ─────────────

class ResultActivity : QuestActivity() {
    companion object {
        fun start(ctx: Context, cat: Category, level: Int, correct: Int, total: Int, mistakes: Int, earned: Int, passed: Boolean) =
            ctx.startActivity(Intent(ctx, ResultActivity::class.java)
                .putExtra("cat", cat.name).putExtra("level", level).putExtra("correct", correct)
                .putExtra("total", total).putExtra("mistakes", mistakes).putExtra("earned", earned)
                .putExtra("passed", passed))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)
        val cat = runCatching { Category.valueOf(intent.getStringExtra("cat") ?: "") }.getOrDefault(Category.RIDDLES)
        val level = intent.getIntExtra("level", 1)
        val correct = intent.getIntExtra("correct", 0)
        val total = intent.getIntExtra("total", Game.QUESTIONS_PER_LEVEL)
        val passed = intent.getBooleanExtra("passed", false)

        findViewById<TextView>(R.id.tvLevelTitle).text = getString(R.string.category_level, getString(cat.title), level)
        findViewById<TextView>(R.id.tvResultTitle).text = if (passed) getString(R.string.level_passed) else getString(R.string.level_failed)
        findViewById<TextView>(R.id.tvCorrect).text =
            if (passed) getString(R.string.score, correct, total) else getString(R.string.score_required, correct, total, Game.PASS_SCORE)
        findViewById<TextView>(R.id.tvStarsEarned).text = "+${intent.getIntExtra("earned", 0)}"
        findViewById<TextView>(R.id.tvMistakes).text = intent.getIntExtra("mistakes", 0).toString()
        findViewById<ImageView>(R.id.ivTrophy).tint(color(if (passed) R.color.yellow else R.color.text_muted))

        findViewById<TextView>(R.id.btnNext).apply {
            text = if (passed) getString(R.string.t_sleduyuschiy_uroven) else getString(R.string.retry)
            setOnClickListener { QuestionActivity.start(this@ResultActivity, cat); finish() }
        }
        findViewById<TextView>(R.id.btnMenu).setOnClickListener { finish() }
    }
}