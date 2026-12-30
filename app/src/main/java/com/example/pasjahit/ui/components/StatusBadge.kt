package com.example.pasjahit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.pasjahit.R
import com.example.pasjahit.ui.theme.StatusAntrianBg
import com.example.pasjahit.ui.theme.StatusAntrianText
import com.example.pasjahit.ui.theme.StatusDijahitBg
import com.example.pasjahit.ui.theme.StatusDijahitText
import com.example.pasjahit.ui.theme.StatusDipotongBg
import com.example.pasjahit.ui.theme.StatusDipotongText
import com.example.pasjahit.ui.theme.StatusSelesaiBg
import com.example.pasjahit.ui.theme.StatusSelesaiText
import com.example.pasjahit.ui.theme.StatusSiapFittingBg
import com.example.pasjahit.ui.theme.StatusSiapFittingText

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor, labelRes) = when (status.uppercase()) {
        "ANTRIAN" -> Triple(StatusAntrianBg, StatusAntrianText, R.string.status_antrian)
        "DIPOTONG" -> Triple(StatusDipotongBg, StatusDipotongText, R.string.status_dipotong)
        "DIJAHIT" -> Triple(StatusDijahitBg, StatusDijahitText, R.string.status_dijahit)
        "SIAP_FITTING" -> Triple(StatusSiapFittingBg, StatusSiapFittingText, R.string.status_siap_fitting)
        "SELESAI" -> Triple(StatusSelesaiBg, StatusSelesaiText, R.string.status_selesai)
        "TERJADWAL" -> Triple(StatusSiapFittingBg, StatusSiapFittingText, R.string.status_terjadwal)
        "DIBATALKAN" -> Triple(StatusAntrianBg, StatusAntrianText, R.string.status_dibatalkan)
        else -> Triple(StatusAntrianBg, StatusAntrianText, R.string.status_antrian)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_small)))
            .background(bgColor)
            .padding(
                horizontal = dimensionResource(R.dimen.padding_badge_h),
                vertical = dimensionResource(R.dimen.padding_badge_v)
            )
    ) {
        Text(
            text = stringResource(labelRes),
            color = textColor,
            fontSize = dimensionResource(R.dimen.text_size_caption).value.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
