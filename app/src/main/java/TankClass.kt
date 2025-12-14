class TankClass {
    var Position: Pair<Int, Int> = Pair(0, 0)
    var Lives : Int = 3
    var TankDirection : Direction = Direction.Up
    var Type : TankType = TankType.WestTank
}

enum class TankType{
    WestTank, EastTank, EnemyTank
}