package com.samkit.costcircle.ui.screens.stats.components

import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.columnSeries
import com.patrykandpatrick.vico.compose.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.Fill
import androidx.compose.foundation.shape.RoundedCornerShape
import com.samkit.costcircle.data.group.dto.MemberStatDto

@Composable
fun MemberBarChart(
    stats: List<MemberStatDto>,
    modifier: Modifier = Modifier
) {
    if (stats.isEmpty()) return

    val modelProducer = remember { CartesianChartModelProducer() }
    LaunchedEffect(stats) {
        modelProducer.runTransaction { columnSeries { series(stats.map { it.total }) } }
    }

    val column = rememberLineComponent(
        fill = Fill(MaterialTheme.colorScheme.primary),
        thickness = 22.dp,
        shape = RoundedCornerShape(topStartPercent = 30, topEndPercent = 30)
    )

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberColumnCartesianLayer(
                columnProvider = ColumnCartesianLayer.ColumnProvider.series(column),
                columnCollectionSpacing = 20.dp
            ),
            startAxis = VerticalAxis.rememberStart(
                valueFormatter = CartesianValueFormatter { _, value, _ -> "₹${value.toInt()}" }
            ),
            bottomAxis = HorizontalAxis.rememberBottom(
                valueFormatter = CartesianValueFormatter { _, value, _ ->
                    stats.getOrNull(value.toInt())?.name?.split(" ")?.firstOrNull() ?: ""
                },
                guideline = null
            )
        ),
        modelProducer = modelProducer,
        modifier = modifier.height(220.dp)
    )
}
