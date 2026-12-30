package app.gwyntel.torquepatches.license

import app.gwyntel.torquepatches.shared.Constants.COMPATIBILITY_TORQUE
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * Torque Pro verifies its Google Play license (LVL) shortly after launch. With the app
 * delisted from the Play Store the licensing service no longer returns a license for the
 * package, so the failure path shows "Unable to verify application license", opens the
 * dead Play Store listing and quits.
 *
 * This patch makes the licensing policy always report a valid license and disables the
 * failure handler, so the license check can no longer stop the app.
 */
@Suppress("unused")
val removeLicenseCheckPatch = patch(
    name = "Remove Play licensing check",
    description = "Disables the Google Play licensing (LVL) check that shuts the app down when the Play Store listing is unavailable.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TORQUE)

    execute {
        // Always report a valid license ("gY") instead of the cached policy result.
        LicensePolicyResultFingerprint.method.returnEarly("gY")

        // Belt and braces: the failure path (dialog, Play Store redirect, quit) can
        // never run.
        LicenseFailureHandlerFingerprint.method.returnEarly()
    }
}
