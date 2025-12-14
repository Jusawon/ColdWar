class Projectile {
    var Position: Pair<Int, Int> = Pair(0, 0)
    var Trajectory : Direction = Direction.Up
    var Speed : Long = 250
    var Owner : TankClass = TankClass()
}