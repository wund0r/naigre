// SPDX-License-Identifier: AGPL-3.0-or-later
package wund0r.naigre.reader.ui

import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import wund0r.naigre.reader.R
import wund0r.naigre.reader.navigation.ReaderTab

class ReaderHeaderGesturesTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @Test fun firstTapIsImmediateAndSecondTapReturnsAfterViewRebuildAndSessionMutation() = onMain {
        val fixture = Fixture()
        val session = ReaderTab.start("book")
        var clicks = 0
        var returns = 0
        var replacement: View? = null
        val original = fixture.header(session, onClick = {
            clicks++
            session.pageIndex = 8
            fixture.root.removeAllViews()
            replacement = fixture.header(session, left = 5, onClick = { clicks++ }, onReturn = { returns++ })
        }, onReturn = { returns++ })
        val time = SystemClock.uptimeMillis()
        fixture.tap(time, 50f)
        assertEquals(1, clicks) // Before a double-tap timeout or another main-thread turn.
        assertNotSame(original, replacement)
        fixture.tap(time + 140, 50f)
        assertEquals(1, clicks)
        assertEquals(1, returns)
        fixture.gestures.clear()
    }

    @Test fun rapidTapsOnDistinctSessionsWithEqualValuesSelectBoth() = onMain {
        val fixture = Fixture()
        val first = ReaderTab.start("book")
        val second = first.copy()
        val clicked = mutableListOf<Int>()
        var returns = 0
        fixture.header(first, onClick = { clicked += 1 }, onReturn = { returns++ })
        fixture.header(second, left = 100, onClick = { clicked += 2 }, onReturn = { returns++ })
        val time = SystemClock.uptimeMillis()
        fixture.tap(time, 50f)
        fixture.tap(time + 100, 150f)
        fixture.tap(time + 200, 50f)
        assertEquals(listOf(1, 2, 1), clicked)
        assertEquals(0, returns)
        fixture.gestures.clear()
    }

    @Test fun draggingAndCancelledTouchesNeverSelectMoveOrReturn() = onMain {
        val fixture = Fixture()
        var actions = 0
        fixture.header(ReaderTab.start("book"), onClick = { actions++ },
            onHold = { actions++; true }, onReturn = { actions++ })
        val time = SystemClock.uptimeMillis()
        fixture.event(time, time, MotionEvent.ACTION_DOWN, 10f)
        fixture.event(time, time + 30, MotionEvent.ACTION_MOVE, 90f)
        fixture.event(time, time + 60, MotionEvent.ACTION_UP, 90f)
        fixture.event(time + 800, time + 800, MotionEvent.ACTION_DOWN, 50f)
        fixture.event(time + 800, time + 830, MotionEvent.ACTION_CANCEL, 50f)
        fixture.event(time + 800, time + 860, MotionEvent.ACTION_UP, 50f)
        assertEquals(0, actions)
        fixture.gestures.clear()
    }

    @Test fun anInterveningTapOnAnotherControlBreaksTheDoubleTapSequence() = onMain {
        val fixture = Fixture()
        var clicks = 0
        var returns = 0
        fixture.header(ReaderTab.start("book"), onClick = { clicks++ }, onReturn = { returns++ })
        fixture.root.addView(TextView(fixture.context).apply { setOnClickListener {} },
            FrameLayout.LayoutParams(100, 100).apply { leftMargin = 100 })
        fixture.root.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.EXACTLY))
        fixture.root.layout(0, 0, 400, 200)
        val time = SystemClock.uptimeMillis()
        fixture.tap(time, 50f)
        fixture.tap(time + 100, 150f)
        fixture.tap(time + 200, 50f)
        assertEquals(2, clicks)
        assertEquals(0, returns)
        fixture.gestures.clear()
    }

    @Test fun holdWithVerticalDriftTransfersOnceAndItsReleaseDoesNotSelectOrReturn() {
        var fixture: Fixture? = null
        var holds = 0
        var otherActions = 0
        val time = SystemClock.uptimeMillis()
        onMain {
            fixture = Fixture().apply {
                header(ReaderTab.start("book"), onClick = { otherActions++ }, onHold = {
                    holds++
                    gestures.clear() // A transfer rebuilds the reading panes and gesture bindings.
                    true
                }, onReturn = { otherActions++ })
                event(time, time, MotionEvent.ACTION_DOWN, 50f)
                event(time, time + 30, MotionEvent.ACTION_MOVE, 50f, 50f + ViewConfiguration.get(context).scaledTouchSlop + 1)
            }
        }
        SystemClock.sleep(ViewConfiguration.getLongPressTimeout().toLong() + 100)
        onMain {
            fixture!!.event(time, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, 50f)
            assertEquals(1, holds)
            assertEquals(0, otherActions)
            fixture!!.gestures.clear()
        }
    }

    @Test fun accessibilityProvidesNamedActionsWithoutRequiringTouchDoubleTaps() = onMain {
        val fixture = Fixture()
        var clicks = 0
        var holds = 0
        var returns = 0
        val header = fixture.header(ReaderTab.start("book"), onClick = { clicks++ },
            onHold = { holds++; true }, onReturn = { returns++ })
        val actions = header.createAccessibilityNodeInfo().actionList
        assertEquals("Move", actions.single { it.id == AccessibilityNodeInfo.ACTION_LONG_CLICK }.label)
        assertEquals("Return", actions.single { it.id == R.id.return_reader_start }.label)
        header.performClick()
        header.performAccessibilityAction(R.id.return_reader_start, null)
        header.performAccessibilityAction(AccessibilityNodeInfo.ACTION_LONG_CLICK, null)
        assertEquals(listOf(1, 1, 1), listOf(clicks, holds, returns))
        fixture.gestures.bindHold(header, null) { false }
        assertFalse(header.isLongClickable)
        fixture.gestures.clear()
    }

    private inner class Fixture {
        val context = instrumentation.targetContext
        val gestures = ReaderHeaderGestures(context)
        val root = FrameLayout(context)

        fun header(session: ReaderTab, left: Int = 0, onClick: () -> Unit = {},
                   onHold: () -> Boolean = { true }, onReturn: () -> Unit = {}): TextView {
            val view = TextView(context).apply { text = "Header" }
            gestures.bind(view, session, onClick, onHold, onReturn, "Move", "Return")
            root.addView(view, FrameLayout.LayoutParams(100, 100).apply { leftMargin = left })
            root.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.EXACTLY))
            root.layout(0, 0, 400, 200)
            return view
        }

        fun tap(time: Long, x: Float) {
            event(time, time, MotionEvent.ACTION_DOWN, x)
            event(time, time + 40, MotionEvent.ACTION_UP, x)
        }

        fun event(down: Long, time: Long, action: Int, x: Float, y: Float = 50f) {
            val event = MotionEvent.obtain(down, time, action, x, y, 0)
            try { gestures.dispatch(event) { root.dispatchTouchEvent(event) } } finally { event.recycle() }
        }
    }

    private fun onMain(test: () -> Unit) = instrumentation.runOnMainSync(test)
}
