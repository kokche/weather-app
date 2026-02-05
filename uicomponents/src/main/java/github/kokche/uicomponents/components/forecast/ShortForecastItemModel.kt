package github.kokche.uicomponents.components.forecast

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import github.kokche.uicomponents.theme.WeatherAppTheme
import github.kokche.uicomponents.utils.WeatherIconMapper

data class ShortForecastItemModel(
    val date: String,
    val temperature: String,
    val icon: String,
    val id: String,
)

@Composable
fun ShortForecastItem(
    model: ShortForecastItemModel,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.width(120.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(model.date)

            Spacer(Modifier.height(4.dp))

            Icon(
                imageVector = WeatherIconMapper.getWeatherIcon(model.icon),
                contentDescription = null,
                tint = WeatherIconMapper.getIconColor(model.icon)
            )

            Spacer(Modifier.height(4.dp))

            Text(
                model.temperature,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Preview
@Composable
private fun ShortForecastItemPreview() {
    WeatherAppTheme {
        ShortForecastItem(
            model = ShortForecastItemModel(
                date = "12:00",
                temperature = "25°",
                icon = "01d",
                id = "123"
            )
        )
    }
}