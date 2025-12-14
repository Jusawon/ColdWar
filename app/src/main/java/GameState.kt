import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import kotlinx.coroutines.flow.MutableStateFlow

class GameState {
    val tanks: MutableList<TankClass> = mutableListOf()
    val projectiles: MutableList<Projectile> = mutableListOf()
    val walls: MutableList<Wall> = mutableListOf()
}