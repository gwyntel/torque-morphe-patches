package app.gwyntel.torquepatches.license

import app.gwyntel.torquepatches.shared.Constants.COMPATIBILITY_TORQUE_1120096
import app.gwyntel.torquepatches.shared.Constants.COMPATIBILITY_TORQUE_1120108
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.Compatibility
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
 *
 * The LVL copy is obfuscated differently in each release, so each supported version gets
 * its own fingerprint pair and Compatibility. Morphe runs only the patch whose
 * Compatibility matches the APK being patched.
 */
private fun removeLicenseCheckPatch(
    compatibility: Compatibility,
    policyResultFingerprint: Fingerprint,
    failureHandlerFingerprint: Fingerprint,
) = patch(
    name = "Remove Play licensing check",
    description = "Disables the Google Play licensing (LVL) check that shuts the app down when the Play Store listing is unavailable.",
    default = true,
) {
    compatibleWith(compatibility)

    execute {
        // Always report a valid license ("gY") instead of the cached policy result.
        policyResultFingerprint.method.returnEarly("gY")

        // Belt and braces: the failure path (dialog, Play Store redirect, quit) can
        // never run.
        failureHandlerFingerprint.method.returnEarly()
    }
}

@Suppress("unused")
val removeLicenseCheckPatch1120108 = removeLicenseCheckPatch(
    COMPATIBILITY_TORQUE_1120108,
    LicensePolicyResultFingerprint,
    LicenseFailureHandlerFingerprint,
)

@Suppress("unused")
val removeLicenseCheckPatch1120096 = removeLicenseCheckPatch(
    COMPATIBILITY_TORQUE_1120096,
    LicensePolicyResultFingerprint1120096,
    LicenseFailureHandlerFingerprint1120096,
)
