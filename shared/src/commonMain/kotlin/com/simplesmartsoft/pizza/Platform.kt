package com.simplesmartsoft.pizza

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform