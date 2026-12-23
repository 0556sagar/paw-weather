import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme

@Composable
fun Theme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        darkTheme = darkTheme,
        colorScheme = if (darkTheme) {
            darkColorScheme().copy(
                background = Color(0xFF0B1026),
                surface = Color(0xFF1B2748),
                primary = Color(0xFF1E88E5),
                secondary = Color(0xFF64B5F6),
                error = Color(0xFFFFCDD2),
            )
        } else {
            lightColorScheme().copy(
                background = Color(0xFFFFFFFF),
                surface = Color(0xFFF5F5F5),
                primary = Color(0xFF1E88E5),
                secondary = Color(0xFF64B5F6),
                error = Color(0xFFFFCDD2),
            )
        },
        textStyle = MaterialTheme.typography.h1,
        content = content
    )
}