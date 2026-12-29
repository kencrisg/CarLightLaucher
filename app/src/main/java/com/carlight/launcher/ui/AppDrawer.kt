package com.carlight.launcher.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import com.carlight.launcher.R
import com.carlight.launcher.apps.AppEntry
import com.carlight.launcher.apps.AppRepository
import com.carlight.launcher.apps.IconPack
import com.carlight.launcher.prefs.Prefs
import com.carlight.launcher.databinding.ActivityHomeBinding
import com.carlight.launcher.databinding.ItemAppBinding

/** Cajón de apps superpuesto. Modo normal (abre la app) o selector (para el dock). */
class AppDrawer(
    private val b: ActivityHomeBinding,
    private val repo: AppRepository,
    private val onLaunch: (AppEntry) -> Unit,
    private val onVisibilityChanged: (Boolean) -> Unit,
) {
    private var pickCallback: ((AppEntry) -> Unit)? = null
    private val iconPx = b.root.resources.getDimensionPixelSize(R.dimen.app_icon)
    private val adapter = Adapter()
    private val prefs = Prefs(b.root.context)
    private val motion = Motion(prefs.effects)
    private var closing = false
    private val iconStyle = prefs.iconStyle
    private val accent = Accent.current(prefs)

    val isOpen: Boolean get() = b.drawer.visibility == View.VISIBLE

    init {
        b.drawerGrid.adapter = adapter
        b.drawerGrid.setOnItemClickListener { _, _, pos, _ ->
            if (closing) return@setOnItemClickListener
            val entry = adapter.getItem(pos)
            val cb = pickCallback
            hide(immediate = true)
            if (cb != null) cb(entry) else onLaunch(entry)
        }
        b.drawerClose.setOnClickListener { hide() }
    }

    fun showAll() = show(R.string.drawer_title, null)

    fun showPicker(cb: (AppEntry) -> Unit) = show(R.string.drawer_pick_title, cb)

    fun hide(immediate: Boolean = false) {
        if (!isOpen || (closing && !immediate)) return
        pickCallback = null
        b.drawer.clearAnimation()
        b.drawer.animate().cancel()
        if (!immediate && motion.enabled) {
            closing = true
            b.drawer.animate().alpha(0f).translationY(12f * b.root.resources.displayMetrics.density)
                .setDuration(160).withEndAction { finishHide() }.start()
        } else finishHide()
    }

    private fun finishHide() {
        closing = false
        b.drawer.visibility = View.GONE
        onVisibilityChanged(false)
    }

    fun refresh() = adapter.notifyDataSetChanged()

    private fun show(title: Int, cb: ((AppEntry) -> Unit)?) {
        pickCallback = cb
        b.drawerTitle.setText(title)
        b.drawerGrid.setSelection(0)
        b.drawer.animate().cancel()
        closing = false
        b.drawer.translationY = 0f
        b.drawer.alpha = 1f
        b.drawer.visibility = View.VISIBLE
        onVisibilityChanged(true)
        if (motion.enabled) b.drawer.enter(220, dy = 12f)
    }

    private inner class Adapter : BaseAdapter() {
        override fun getCount() = repo.apps.size
        override fun getItem(position: Int) = repo.apps[position]
        override fun getItemId(position: Int) = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val ib = convertView?.tag as? ItemAppBinding
                ?: ItemAppBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                    .also { it.root.tag = it }
            val entry = getItem(position)
            ib.label.text = entry.label
            IconPack.bind(ib.icon, entry.pkg, entry.component, iconPx, iconStyle, accent)
            return ib.root
        }
    }
}
