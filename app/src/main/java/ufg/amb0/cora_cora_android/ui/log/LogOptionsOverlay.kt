package ufg.amb0.cora_cora_android.ui.log

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.PopupWindow
import ufg.amb0.cora_cora_android.R

class LogOptionsOverlay(
    private val context: Context,
    private val anchor: View,
    private val onProductClick: () -> Unit,
    private val onMovementClick: () -> Unit,
    private val onDismiss: () -> Unit = {}
) {
    private var popup: PopupWindow? = null

    fun toggle() {
        if (popup?.isShowing == true) {
            dismiss()
        } else {
            show()
        }
    }

    fun dismiss() {
        popup?.dismiss()
        popup = null
        onDismiss()
    }

    private fun show() {
        val content = LayoutInflater.from(context).inflate(R.layout.overlay_log_options, null)

        content.findViewById<LinearLayout>(R.id.log_option_product).setOnClickListener {
            onProductClick()
            dismiss()
        }
        content.findViewById<LinearLayout>(R.id.log_option_movement).setOnClickListener {
            onMovementClick()
            dismiss()
        }

        popup = PopupWindow(
            content,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            true
        ).apply {
            elevation = 16f
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            isOutsideTouchable = true
            setOnDismissListener { onDismiss() }
        }

        val location = IntArray(2)
        anchor.getLocationOnScreen(location)
        val yOffset = -anchor.height - content.resources.getDimensionPixelSize(R.dimen.log_overlay_offset_y)
        popup?.showAtLocation(anchor, Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, location[1] + yOffset)
    }
}
