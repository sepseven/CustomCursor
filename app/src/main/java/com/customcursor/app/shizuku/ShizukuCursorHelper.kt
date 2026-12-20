package com.customcursor.app.shizuku

/**
 * AOSP 15 has no IInputManager.setCustomPointerIcon. Its setPointerIcon
 * requires the hovered window's input token and current pointer identifiers.
 * Shizuku permission cannot supply a global override. Avoid requesting
 * privileges or retaining a permission listener for an unsupported operation.
 */
object ShizukuCursorHelper {
    const val STATUS = "Shizuku cannot replace the system pointer on stock Android 15."
}
