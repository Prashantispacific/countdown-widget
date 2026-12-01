package dev.countdown.clean.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class LegalDocType(val title: String) {
    PRIVACY("Privacy Policy"),
    TERMS("Terms & Conditions"),
    LICENSES("Open Source Licenses")
}

@Composable
fun LegalDocumentDialog(
    docType: LegalDocType,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = docType.title,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                when (docType) {
                    LegalDocType.PRIVACY -> PrivacyPolicyContent()
                    LegalDocType.TERMS -> TermsContent()
                    LegalDocType.LICENSES -> LicensesContent()
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun LegalSection(heading: String, body: String) {
    Text(
        text = heading,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = body,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(14.dp))
}

@Composable
private fun PrivacyPolicyContent() {
    LegalSection(
        "1. Zero Data Collection",
        "Countdown is designed to be 100% offline and private. The app does not request INTERNET permission and cannot transmit, sell, or share any personal data, usage analytics, crash logs, or device identifiers."
    )
    LegalSection(
        "2. Local Storage Only",
        "All countdowns, notes, styles, and widget bindings are stored strictly on your device in a private SQLite database. Uninstalling the app or clearing app data removes this information unless you export a local JSON backup."
    )
    LegalSection(
        "3. Optional Permissions",
        "• Calendar (READ_CALENDAR): Requested only if you choose 'Import from Calendar'. Calendar titles and dates are read locally and never leave your device.\n" +
            "• Notifications (POST_NOTIFICATIONS): Requested only when you set a reminder on Android 13+.\n" +
            "• Alarms & Boot (USE_EXACT_ALARM / RECEIVE_BOOT_COMPLETED): Used solely to refresh home screen widgets at midnight and fire your local reminders."
    )
    LegalSection(
        "4. Backups",
        "When you export a JSON backup, the file is saved only to the location you pick via Android's system file picker."
    )
}

@Composable
private fun TermsContent() {
    LegalSection(
        "1. Acceptance of Terms",
        "By using Countdown, you agree to these Terms & Conditions for personal, non-commercial, and productivity use."
    )
    LegalSection(
        "2. Local Responsibility & Backups",
        "Because Countdown operates offline without cloud sync, you are responsible for maintaining backups of important dates using the built-in JSON Export feature before uninstalling or resetting your device."
    )
    LegalSection(
        "3. Reminders & System Battery Optimization",
        "Countdown schedules local alarms for reminders and midnight widget updates. Some device manufacturers apply aggressive battery optimization that can delay background alarms; check your device battery settings if exact-minute reminders are critical."
    )
    LegalSection(
        "4. Disclaimer of Warranty",
        "This software is provided 'as is', without warranty of any kind, express or implied."
    )
}

@Composable
private fun LicensesContent() {
    LegalSection(
        "Countdown (MIT License)",
        "Source code available for public inspection at:\nhttps://github.com/Prashantispacific/countdown-widget"
    )
    LegalSection(
        "AndroidX & Jetpack Compose",
        "Copyright (C) The Android Open Source Project\nLicensed under the Apache License, Version 2.0."
    )
    LegalSection(
        "Material Components for Android",
        "Copyright (C) The Android Open Source Project\nLicensed under the Apache License, Version 2.0."
    )
    LegalSection(
        "Kotlin Standard Library & Coroutines",
        "Copyright (C) JetBrains s.r.o.\nLicensed under the Apache License, Version 2.0."
    )
}
