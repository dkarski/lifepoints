package dev.dkarski.tcglivecounter

import androidx.annotation.DrawableRes

/** Central app configuration. Contact details live only here. */
object AppConfig {
    /** Developer contact for feedback. Leave empty to hide every feedback action in the app. */
    const val DEVELOPER_EMAIL = "daniel.karski5q@gmail.com"

    /** Shown in Settings > About. */
    const val DEVELOPER_NAME = "Daniel Karski"

    /** Subject suffix of the general contact e-mail from Settings ("Lifepoints — Feedback"). */
    const val CONTACT_SUBJECT = "Feedback"

    /** Prefix of feedback e-mail subjects, e.g. "Lifepoints — History". */
    const val FEEDBACK_SUBJECT_PREFIX = "Lifepoints"

    /**
     * What About shows with the app name: the launcher icon above it, or the app's own illustration below the contact.
     * For an illustration use, for example, `AboutHeader.Illustration(R.drawable.ill_about)`.
     */
    val ABOUT_HEADER: AboutHeader = AboutHeader.Icon
}

/** The two About headers. Choose one per app in [AppConfig.ABOUT_HEADER]. */
sealed interface AboutHeader {
    /** The launcher icon (`ic_launcher_foreground`) above the name: the same mark as on the home screen. */
    data object Icon : AboutHeader

    /**
     * The app's own line illustration between the contact and the rows, instead of the icon. Draw it wide and low
     * (Unfurling: 360 × 100 dp) in black on transparent; it is tinted with the ink colour and is decoration only.
     * It takes only the space the rows leave, so About never scrolls.
     */
    data class Illustration(@DrawableRes val drawable: Int) : AboutHeader
}
