package app.gwyntel.torquepatches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TORQUE_1120108 = Compatibility(
        name = "Torque",
        packageName = "org.prowl.torque",
        apkFileType = ApkFileType.APK,
        // Dark launcher icon background.
        appIconColor = 0x1F1F1F,
        targets = listOf(
            // Version 1.12.108 is the last Play Store release (delisted December 2026).
            AppTarget(
                version = "1.12.108"
            )
        )
    )

    val COMPATIBILITY_TORQUE_1120096 = Compatibility(
        name = "Torque",
        packageName = "org.prowl.torque",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1F1F1F,
        targets = listOf(
            // Older release circulating as a mirror copy; different obfuscation.
            AppTarget(
                version = "1.12.96"
            )
        )
    )
}
