package app.gwyntel.torquepatches.backup

import app.gwyntel.torquepatches.shared.Constants.COMPATIBILITY_TORQUE_1120108
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch

/**
 * Torque 1.12.108 targets Android 14 (targetSdk 34). On Android 14+ the platform enables
 * `dalvik.system.ZipPathValidator` for those apps: opening a ZipFile whose entry names start
 * with "/" (or contain "..") throws ZipException.
 *
 * Torque's own "Backup all settings" writes entry names like "/sharedPreferences" and its
 * "Restore all settings" checks for exactly those names with java.util.zip.ZipFile, so on
 * Android 14+ every restore fails with "This is not a Torque Pro backup file".
 *
 * This fingerprint finds the zip-entry check method (static, (File, String) -> boolean) in
 * 1.12.108: it opens a ZipFile, enumerates its entries and compares ZipEntry.getName() with
 * String.equals.
 */
internal object BackupZipEntryCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/io/File;", "Ljava/lang/String;"),
    isStatic = true,
    filters = listOf(
        methodCall(
            definingClass = "Ljava/util/zip/ZipFile;",
            name = "entries",
        ),
        methodCall(
            definingClass = "Ljava/util/zip/ZipEntry;",
            name = "getName",
        ),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "equals",
        ),
    ),
)

@Suppress("unused")
val fixBackupRestorePatch1120108 = patch(
    name = "Fix backup restore on Android 14+",
    description = "Calls ZipPathValidator.clearCallback() before the backup zip check so \"Restore all settings\" accepts Torque's own backup format on Android 14+ (1.12.108 targets SDK 34).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TORQUE_1120108)

    execute {
        BackupZipEntryCheckFingerprint.method.addInstructions(
            0,
            """
                sget v3, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                const/16 v4, 0x22
                if-lt v3, v4, :skip_zip_path_validator
                invoke-static {}, Ldalvik/system/ZipPathValidator;->clearCallback()V
                :skip_zip_path_validator
            """,
        )
    }
}
