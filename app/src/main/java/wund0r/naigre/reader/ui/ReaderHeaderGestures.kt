// SPDX-License-Identifier: AGPL-3.0-or-later
package wund0r.naigre.reader.ui

import android.annotation.SuppressLint
import android.content.Context
import android.os.SystemClock
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.accessibility.AccessibilityNodeInfo
import wund0r.naigre.reader.R
import wund0r.naigre.reader.navigation.ReaderTab
import java.util.IdentityHashMap
import kotlin.math.abs

/** The title and its surrounding header share one recognizer for the reading session. */
class ReaderHeaderGestures(private val context: Context) {
    private val presses = IdentityHashMap<ReaderTab, Press>()
    private var lastTarget: ReaderTab? = null
    private var downReachedHeader = false

    /** Only consecutive taps on one header form a double tap; other controls interrupt it. */
    fun dispatch(event: MotionEvent, dispatchToViews: () -> Boolean): Boolean {
        if (event.actionMasked != MotionEvent.ACTION_DOWN) return dispatchToViews()
        downReachedHeader = false
        return try { dispatchToViews() } finally { if (!downReachedHeader) cancel() }
    }

    @SuppressLint("ClickableViewAccessibility") // Touch taps call performClick; return has a named accessibility action.
    fun bind(
        view: View,
        session: ReaderTab,
        onClick: () -> Unit,
        onHold: () -> Boolean,
        onReturn: () -> Unit,
        holdLabel: String?,
        returnLabel: String,
    ) {
        val press = presses.getOrPut(session) { Press() }
        view.setOnClickListener { onClick() }
        bindHold(view, holdLabel, onHold)
        accessibility(view, holdLabel, returnLabel, onReturn)
        view.setOnTouchListener { target, event ->
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                downReachedHeader = true
                if (lastTarget !== session) cancel()
                lastTarget = session
            }
            press.touch(target, event, onReturn)
        }
    }

    fun bindHold(view: View, label: String?, onHold: () -> Boolean) {
        view.setOnLongClickListener(if (label == null) null else View.OnLongClickListener { onHold() })
        view.isLongClickable = label != null
        accessibility(view, label)
    }

    fun unbind(view: View) {
        view.setOnTouchListener(null)
        view.setOnClickListener(null)
        view.isClickable = false
        bindHold(view, null) { false }
    }

    fun forget(session: ReaderTab) {
        presses.remove(session)?.cancel()
        if (lastTarget === session) lastTarget = null
    }

    fun cancel() {
        lastTarget = null
        presses.values.forEach { it.cancel() }
    }

    fun clear() {
        cancel()
        presses.clear()
    }

    private fun accessibility(view: View, holdLabel: String?, returnLabel: String? = null, onReturn: (() -> Unit)? = null) {
        view.accessibilityDelegate = object : View.AccessibilityDelegate() {
            override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                if (holdLabel != null) info.addAction(AccessibilityNodeInfo.AccessibilityAction(
                    AccessibilityNodeInfo.ACTION_LONG_CLICK, holdLabel,
                ))
                if (returnLabel != null) info.addAction(AccessibilityNodeInfo.AccessibilityAction(
                    R.id.return_reader_start, returnLabel,
                ))
            }

            override fun performAccessibilityAction(host: View, action: Int, args: android.os.Bundle?): Boolean {
                if (action == R.id.return_reader_start && onReturn != null) {
                    onReturn()
                    return true
                }
                return super.performAccessibilityAction(host, action, args)
            }
        }
    }

    private inner class Press {
        private val slop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
        private var target: View? = null
        private var downX = 0f
        private var doubleTap = false
        private var held = false
        private val detector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent) = true
            override fun onDoubleTap(e: MotionEvent): Boolean {
                doubleTap = true
                return true
            }
            override fun onLongPress(e: MotionEvent) {
                held = true // A hold consumes its release even when this session cannot move.
                target?.isPressed = false
                target?.performLongClick()
            }
        })

        fun touch(view: View, event: MotionEvent, returnAction: () -> Unit): Boolean {
            val action = event.actionMasked
            if (action == MotionEvent.ACTION_CANCEL || event.pointerCount > 1) {
                if (target === view) cancel()
                return true
            }
            if (action == MotionEvent.ACTION_DOWN) {
                target = view
                doubleTap = false
                held = false
                downX = event.rawX
                view.isPressed = true
            }
            if (target !== view) return true
            // Leave horizontal drags to the strip. For other motion use the same
            // padded view bounds as Android buttons, so ordinary finger drift still clicks.
            if (abs(event.rawX - downX) > slop || event.x < -slop || event.x >= view.width + slop ||
                event.y < -slop || event.y >= view.height + slop) {
                cancel()
                return true
            }
            // Accepted drift must keep both the click and the detector's hold timer alive.
            if (action == MotionEvent.ACTION_MOVE) return true
            val screenEvent = MotionEvent.obtain(event)
            try {
                // Holder/label bounds and active typography can change between the two taps.
                screenEvent.offsetLocation(event.rawX - event.x, event.rawY - event.y)
                detector.onTouchEvent(screenEvent)
            } finally { screenEvent.recycle() }
            if (action == MotionEvent.ACTION_UP) {
                target = null
                view.isPressed = false
                if (!held) {
                    if (doubleTap) returnAction() else view.performClick()
                }
            }
            return true
        }

        fun cancel() {
            target?.isPressed = false
            target = null
            val time = SystemClock.uptimeMillis()
            val event = MotionEvent.obtain(time, time, MotionEvent.ACTION_CANCEL, 0f, 0f, 0)
            try { detector.onTouchEvent(event) } finally { event.recycle() }
        }
    }
}
