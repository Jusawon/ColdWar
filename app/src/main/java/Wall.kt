class Wall {
    var Position : Pair<Int, Int> = Pair(0, 0)
    var Type : WallType = WallType.Brick

}

enum class WallType{
    Brick, Steel
}