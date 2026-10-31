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

/** Recognizers belong to reading sessions, since selecting a tab replaces its views. */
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
        private var onReturn: (() -> Unit)? = null
        private var down = false
        private var moved = false
        private var downX = 0f
        private var downY = 0f
        private var click = false
        private var returnToStart = false
        private val detector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent) = true
            override fun onSingleTapUp(e: MotionEvent): Boolean { click = !moved; return true }
            override fun onDoubleTap(e: MotionEvent) = true
            override fun onDoubleTapEvent(e: MotionEvent): Boolean {
                if (e.actionMasked == MotionEvent.ACTION_UP) returnToStart = !moved
                return true
            }
            override fun onLongPress(e: MotionEvent) {
                moved = true // A hold consumes its release even when this session cannot move.
                target?.isPressed = false
                target?.performLongClick()
            }
        })

        fun touch(view: View, event: MotionEvent, returnAction: () -> Unit): Boolean {
            if (event.actionMasked == MotionEvent.ACTION_CANCEL) {
                // Removing a tab view during its completed click can send a late CANCEL.
                if (down) cancel()
                return true
            }
            if (event.pointerCount > 1) { cancel(); return true }
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                target = view
                onReturn = returnAction
                down = true
                moved = false
                click = false
                returnToStart = false
                downX = event.rawX
                downY = event.rawY
                view.isPressed = true
            }
            if (!down) return true
            if (event.actionMasked == MotionEvent.ACTION_MOVE &&
                ((event.rawX - downX) * (event.rawX - downX) + (event.rawY - downY) * (event.rawY - downY)) > slop * slop) {
                moved = true
                target?.isPressed = false
            }
            val screenEvent = MotionEvent.obtain(event)
            try {
                // Holder/label bounds and active typography can change between the two taps.
                screenEvent.offsetLocation(event.rawX - event.x, event.rawY - event.y)
                detector.onTouchEvent(screenEvent)
            } finally { screenEvent.recycle() }
            if (event.actionMasked == MotionEvent.ACTION_UP) {
                val clickedView = target
                val returnCallback = onReturn
                val doReturn = returnToStart && !moved
                val doClick = click && !moved
                down = false
                target = null
                onReturn = null
                clickedView?.isPressed = false
                // Finish recognizer bookkeeping before a callback removes/rebuilds views.
                if (doReturn) returnCallback?.invoke() else if (doClick) clickedView?.performClick()
            }
            return true
        }

        fun cancel() {
            down = false
            target?.isPressed = false
            target = null
            onReturn = null
            click = false
            returnToStart = false
            val time = SystemClock.uptimeMillis()
            val event = MotionEvent.obtain(time, time, MotionEvent.ACTION_CANCEL, 0f, 0f, 0)
            try { detector.onTouchEvent(event) } finally { event.recycle() }
        }
    }
}
