package com.kmp.imagegeneratorapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform