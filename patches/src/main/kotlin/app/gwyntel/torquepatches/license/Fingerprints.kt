package app.gwyntel.torquepatches.license

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * The Google Play licensing (LVL) policy result check.
 *
 * Torque's copy of ServerManagedPolicy exposes its cached license state as a string:
 * "gY" when the license is valid and "gX" when it is not. The method returns one of
 * the two after comparing the cached validity timestamp with the current time.
 */
internal object LicensePolicyResultFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    isStatic = false,
    filters = listOf(
        string("gX"),
        string("gY"),
        methodCall(
            definingClass = "Ljava/lang/System;",
            name = "currentTimeMillis",
        ),
        opcode(Opcode.RETURN_OBJECT),
    ),
)

/**
 * The license failure handler.
 *
 * Called when the LVL check does not produce a valid license. It clears the licensing
 * salt stored in FrontPage and starts the thread that shows the "Unable to verify
 * application license" dialog, opens the Play Store listing, and quits the app.
 */
internal object LicenseFailureHandlerFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    isStatic = true,
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SPUT_OBJECT,
            definingClass = "Lorg/prowl/torque/landing/FrontPage;",
            type = "[B",
        ),
        methodCall(
            definingClass = "Ljava/lang/Thread;",
            name = "start",
        ),
    ),
)

/**
 * 1.12.96 variant of the policy result check.
 *
 * Older obfuscation: the policy verdict method takes the cached state code as an
 * Int parameter and returns "gY" (licensed) or "gX" (not licensed) in the
 * opposite string order from 1.12.108.
 */
internal object LicensePolicyResultFingerprint1120096 : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("I"),
    isStatic = false,
    filters = listOf(
        string("gY"),
        string("gX"),
        methodCall(
            definingClass = "Ljava/lang/System;",
            name = "currentTimeMillis",
        ),
        opcode(Opcode.RETURN_OBJECT),
    ),
)

/**
 * 1.12.96 variant of the license failure handler.
 *
 * It is an instance method on the FrontPage license-callback class that clears
 * the licensing salt and starts the failure thread (dialog, Play Store
 * redirect, quit).
 */
internal object LicenseFailureHandlerFingerprint1120096 : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    isStatic = false,
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SPUT_OBJECT,
            definingClass = "Lorg/prowl/torque/landing/FrontPage;",
            type = "[B",
        ),
        methodCall(
            definingClass = "Ljava/lang/Thread;",
            name = "start",
        ),
    ),
)
