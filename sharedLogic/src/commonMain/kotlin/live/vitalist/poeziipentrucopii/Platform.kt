package live.vitalist.poeziipentrucopii

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
