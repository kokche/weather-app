package github.kokche.uicomponents.components.forecast

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import github.kokche.uicomponents.utils.WeatherIconMapper


data class FullForecastItemModel(
    val id: String,
    val day: String,
    val description: String,
    val maxTemp: String,
    val minTemp: String,
    val icon: String,
)

@Composable
fun ForecastItem(
    day: FullForecastItemModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = WeatherIconMapper.getWeatherIcon(day.icon),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = WeatherIconMapper.getIconColor(day.icon)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(day.day)
                    Text(
                        day.description,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Text("${day.maxTemp} / ${day.minTemp}")
        }
    }
}
