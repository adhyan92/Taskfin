package com.example.taskfin.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView

/** Dasar swipe-to-delete: background merah + ikon tempat sampah muncul saat item digeser. */
abstract class SwipeToDeleteCallback(context: Context) : ItemTouchHelper.SimpleCallback(
    0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
) {
    private val background = ColorDrawable(Color.parseColor("#BA1A1A"))
    private val icon: Drawable? = ContextCompat.getDrawable(context, android.R.drawable.ic_menu_delete)
        ?.apply { setTint(Color.WHITE) }
    private val iconMargin = (16 * context.resources.displayMetrics.density).toInt()

    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean = false

    override fun onChildDraw(
        c: Canvas,
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dX: Float,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean
    ) {
        val itemView = viewHolder.itemView
        val top = itemView.top
        val bottom = itemView.bottom

        when {
            dX > 0 -> {
                background.setBounds(itemView.left, top, itemView.left + dX.toInt(), bottom)
                background.draw(c)
                icon?.let {
                    val iconTop = top + (bottom - top - it.intrinsicHeight) / 2
                    val iconLeft = itemView.left + iconMargin
                    it.setBounds(iconLeft, iconTop, iconLeft + it.intrinsicWidth, iconTop + it.intrinsicHeight)
                    it.draw(c)
                }
            }
            dX < 0 -> {
                background.setBounds(itemView.right + dX.toInt(), top, itemView.right, bottom)
                background.draw(c)
                icon?.let {
                    val iconTop = top + (bottom - top - it.intrinsicHeight) / 2
                    val iconRight = itemView.right - iconMargin
                    it.setBounds(iconRight - it.intrinsicWidth, iconTop, iconRight, iconTop + it.intrinsicHeight)
                    it.draw(c)
                }
            }
            else -> background.setBounds(0, 0, 0, 0)
        }

        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
    }
}