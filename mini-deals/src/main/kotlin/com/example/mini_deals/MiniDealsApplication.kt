package com.example.mini_deals

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableAsync

@SpringBootApplication
@EnableAsync
class MiniDealsApplication

fun main(args: Array<String>) {
	runApplication<MiniDealsApplication>(*args)
}
