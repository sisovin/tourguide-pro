package com.tourguidepro.backend.utils

import org.slf4j.Logger
import org.slf4j.LoggerFactory

inline fun <reified T> T.logger(): Logger = LoggerFactory.getLogger(T::class.java)

fun Logger.info(message: String) = info(message)
fun Logger.warn(message: String) = warn(message)
fun Logger.error(message: String, throwable: Throwable? = null) = error(message, throwable)
