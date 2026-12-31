package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.DrawableRes
import com.example.R

/**
 * Base provider for all 30 Christian symbol widgets (1x1 and 2x1).
 * Intentionally registers NO PendingIntent / click listener so every symbol widget
 * is purely decorative as requested.
 */
abstract class BaseSymbolWidgetProvider(
    @DrawableRes private val iconRes: Int,
    private val isWide: Boolean,
    private val isBlank: Boolean = false,
) : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val layoutRes = if (isWide) R.layout.widget_symbol_2x1 else R.layout.widget_symbol_1x1
        for (id in appWidgetIds) {
            val views = RemoteViews(context.packageName, layoutRes)
            if (isBlank) {
                views.setViewVisibility(R.id.symbol_icon, View.INVISIBLE)
            } else {
                views.setViewVisibility(R.id.symbol_icon, View.VISIBLE)
                views.setImageViewResource(R.id.symbol_icon, iconRes)
            }
            appWidgetManager.updateAppWidget(id, views)
        }
    }
}

// 1x1 Decorative Symbol Widgets (30 total)
class SymAlphaOmega1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_alpha_omega, false)
class SymBible1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_bible, false)
class SymBlank1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_blank, false, isBlank = true)
class SymCelticCross1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_celtic_cross, false)
class SymChiRho1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_chi_rho, false)
class SymCommunionCup1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_communion_cup, false)
class SymCross1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_cross, false)
class SymCrownOfLife1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_crown_of_life, false)
class SymCrownOfThorns1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_crown_of_thorns, false)
class SymDove1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_dove, false)
class SymDrapedCross1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_draped_cross, false)
class SymEmptyTomb1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_empty_tomb, false)
class SymFish1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_fish, false)
class SymFlame1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_flame, false)
class SymGrapes1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_grapes, false)
class SymHeartCross1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_heart_cross, false)
class SymIchthys1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_ichthys, false)
class SymLamb1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_lamb, false)
class SymMountain1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_mountain, false)
class SymNoahsArk1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_noahs_ark, false)
class SymOliveBranch1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_olive_branch, false)
class SymOpenCross1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_open_cross, false)
class SymRainbow1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_rainbow, false)
class SymShepherdsStaff1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_shepherds_staff, false)
class SymStarOfBethlehem1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_star_of_bethlehem, false)
class SymStoneTablets1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_stone_tablets, false)
class SymSunrise1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_sunrise, false)
class SymThreeCrosses1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_three_crosses, false)
class SymThreeNails1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_three_nails, false)
class SymWheat1x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_wheat, false)

// 2x1 Decorative Symbol Widgets (30 total)
class SymAlphaOmega2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_alpha_omega, true)
class SymBible2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_bible, true)
class SymBlank2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_blank, true, isBlank = true)
class SymCelticCross2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_celtic_cross, true)
class SymChiRho2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_chi_rho, true)
class SymCommunionCup2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_communion_cup, true)
class SymCross2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_cross, true)
class SymCrownOfLife2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_crown_of_life, true)
class SymCrownOfThorns2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_crown_of_thorns, true)
class SymDove2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_dove, true)
class SymDrapedCross2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_draped_cross, true)
class SymEmptyTomb2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_empty_tomb, true)
class SymFish2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_fish, true)
class SymFlame2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_flame, true)
class SymGrapes2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_grapes, true)
class SymHeartCross2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_heart_cross, true)
class SymIchthys2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_ichthys, true)
class SymLamb2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_lamb, true)
class SymMountain2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_mountain, true)
class SymNoahsArk2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_noahs_ark, true)
class SymOliveBranch2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_olive_branch, true)
class SymOpenCross2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_open_cross, true)
class SymRainbow2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_rainbow, true)
class SymShepherdsStaff2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_shepherds_staff, true)
class SymStarOfBethlehem2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_star_of_bethlehem, true)
class SymStoneTablets2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_stone_tablets, true)
class SymSunrise2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_sunrise, true)
class SymThreeCrosses2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_three_crosses, true)
class SymThreeNails2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_three_nails, true)
class SymWheat2x1 : BaseSymbolWidgetProvider(R.drawable.ic_sym_wheat, true)
