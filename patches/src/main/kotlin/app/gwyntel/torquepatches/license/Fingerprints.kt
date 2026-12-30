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
