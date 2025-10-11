package com.tourguidepro.backend.logging

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.LoggerContext
import ch.qos.logback.classic.encoder.PatternLayoutEncoder
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.ConsoleAppender
import ch.qos.logback.core.rolling.RollingFileAppender
import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy
import ch.qos.logback.core.util.FileSize
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import java.nio.file.Paths

/**
 * Centralized logging configuration for TourGuide Pro backend
 */
object LoggingConfig {

    private const val LOG_PATTERN = "%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"
    private const val LOG_DIR = "logs"
    private const val LOG_FILE = "tourguide-pro.log"

    fun configure() {
        val context = LoggerFactory.getILoggerFactory() as LoggerContext

        // Reset existing configuration
        context.reset()

        // Create console appender
        val consoleAppender = createConsoleAppender(context)

        // Create file appender
        val fileAppender = createFileAppender(context)

        // Configure root logger
        val rootLogger = context.getLogger(Logger.ROOT_LOGGER_NAME)
        rootLogger.level = Level.INFO
        rootLogger.addAppender(consoleAppender)
        rootLogger.addAppender(fileAppender)

        // Configure specific loggers
        configurePackageLoggers(context, consoleAppender, fileAppender)

        // Log configuration completion
        val logger = LoggerFactory.getLogger(LoggingConfig::class.java)
        logger.info("Logging configuration initialized")
    }

    private fun createConsoleAppender(context: LoggerContext): ConsoleAppender<ILoggingEvent> {
        val consoleAppender = ConsoleAppender<ILoggingEvent>()
        consoleAppender.context = context
        consoleAppender.name = "CONSOLE"

        val encoder = PatternLayoutEncoder()
        encoder.context = context
        encoder.pattern = LOG_PATTERN
        encoder.start()

        consoleAppender.encoder = encoder
        consoleAppender.start()

        return consoleAppender
    }

    private fun createFileAppender(context: LoggerContext): RollingFileAppender<ILoggingEvent> {
        val fileAppender = RollingFileAppender<ILoggingEvent>()
        fileAppender.context = context
        fileAppender.name = "FILE"

        // Create logs directory if it doesn't exist
        val logDir = Paths.get(LOG_DIR).toFile()
        if (!logDir.exists()) {
            logDir.mkdirs()
        }

        // Configure rolling policy
        val rollingPolicy = SizeAndTimeBasedRollingPolicy<ILoggingEvent>()
        rollingPolicy.context = context
        rollingPolicy.fileNamePattern = "$LOG_DIR/$LOG_FILE.%d{yyyy-MM-dd}.%i.gz"
        rollingPolicy.setMaxFileSize(FileSize.valueOf("10MB"))
        rollingPolicy.maxHistory = 30
        rollingPolicy.setParent(fileAppender)
        rollingPolicy.start()

        fileAppender.rollingPolicy = rollingPolicy
        fileAppender.file = "$LOG_DIR/$LOG_FILE"

        val encoder = PatternLayoutEncoder()
        encoder.context = context
        encoder.pattern = LOG_PATTERN
        encoder.start()

        fileAppender.encoder = encoder
        fileAppender.start()

        return fileAppender
    }

    private fun configurePackageLoggers(
        context: LoggerContext,
        consoleAppender: ConsoleAppender<ILoggingEvent>,
        fileAppender: RollingFileAppender<ILoggingEvent>
    ) {
        // Database operations - more detailed logging
        val dbLogger = context.getLogger("com.tourguidepro.backend.database")
        dbLogger.level = Level.DEBUG
        dbLogger.addAppender(consoleAppender)
        dbLogger.addAppender(fileAppender)

        // API endpoints - info level
        val apiLogger = context.getLogger("com.tourguidepro.backend.api")
        apiLogger.level = Level.INFO
        apiLogger.addAppender(consoleAppender)
        apiLogger.addAppender(fileAppender)

        // Authentication - warn level and above
        val authLogger = context.getLogger("com.tourguidepro.backend.auth")
        authLogger.level = Level.WARN
        authLogger.addAppender(consoleAppender)
        authLogger.addAppender(fileAppender)

        // External services (Stripe, SendGrid, etc.) - info level
        val servicesLogger = context.getLogger("com.tourguidepro.backend.services")
        servicesLogger.level = Level.INFO
        servicesLogger.addAppender(consoleAppender)
        servicesLogger.addAppender(fileAppender)

        // Security events - always log
        val securityLogger = context.getLogger("com.tourguidepro.backend.security")
        securityLogger.level = Level.INFO
        securityLogger.addAppender(consoleAppender)
        securityLogger.addAppender(fileAppender)
    }
}

/**
 * Application logger with structured logging capabilities
 */
class ApplicationLogger(private val logger: org.slf4j.Logger) {

    fun info(message: String, vararg args: Any?) {
        logger.info(message, *args)
    }

    fun warn(message: String, vararg args: Any?) {
        logger.warn(message, *args)
    }

    fun error(message: String, throwable: Throwable? = null, vararg args: Any?) {
        if (throwable != null) {
            logger.error(message, throwable, *args)
        } else {
            logger.error(message, *args)
        }
    }

    fun debug(message: String, vararg args: Any?) {
        logger.debug(message, *args)
    }

    /**
     * Log with context information
     */
    fun infoWithContext(message: String, context: Map<String, String>, vararg args: Any?) {
        context.forEach { (key, value) -> MDC.put(key, value) }
        try {
            logger.info(message, *args)
        } finally {
            context.keys.forEach { MDC.remove(it) }
        }
    }

    /**
     * Log API request
     */
    fun logApiRequest(method: String, path: String, statusCode: Int, duration: Long, userId: String? = null) {
        val context = mutableMapOf(
            "method" to method,
            "path" to path,
            "status" to statusCode.toString(),
            "duration" to duration.toString()
        )
        userId?.let { context["userId"] = it }

        infoWithContext("API Request: $method $path -> $statusCode (${duration}ms)", context)
    }

    /**
     * Log database operation
     */
    fun logDatabaseOperation(operation: String, table: String, duration: Long, success: Boolean) {
        val level = if (success) "info" else "error"
        val context = mapOf(
            "operation" to operation,
            "table" to table,
            "duration" to duration.toString(),
            "success" to success.toString()
        )

        infoWithContext("DB Operation: $operation on $table (${duration}ms)", context)
    }

    /**
     * Log authentication event
     */
    fun logAuthEvent(event: String, userId: String? = null, ipAddress: String? = null, success: Boolean) {
        val context = mutableMapOf(
            "event" to event,
            "success" to success.toString()
        )
        userId?.let { context["userId"] = it }
        ipAddress?.let { context["ipAddress"] = it }

        if (success) {
            infoWithContext("Auth Event: $event", context)
        } else {
            warn("Auth Event: $event", context)
        }
    }

    /**
     * Log business event
     */
    fun logBusinessEvent(event: String, details: Map<String, Any>) {
        val context = details.mapValues { it.value.toString() }
        infoWithContext("Business Event: $event", context)
    }

    companion object {
        fun getLogger(name: String): ApplicationLogger {
            return ApplicationLogger(LoggerFactory.getLogger(name))
        }

        fun getLogger(clazz: Class<*>): ApplicationLogger {
            return ApplicationLogger(LoggerFactory.getLogger(clazz))
        }
    }
}

/**
 * Performance monitoring utilities
 */
object PerformanceMonitor {

    val logger = ApplicationLogger.getLogger(PerformanceMonitor::class.java)

    /**
     * Measure execution time of a block
     */
    inline fun <T> measureTime(operation: String, block: () -> T): T {
        val startTime = System.nanoTime()
        try {
            val result = block()
            val durationMs = (System.nanoTime() - startTime) / 1_000_000
            logger.debug("Performance: $operation took ${durationMs}ms")
            return result
        } catch (e: Exception) {
            val durationMs = (System.nanoTime() - startTime) / 1_000_000
            logger.error("Performance: $operation failed after ${durationMs}ms", e)
            throw e
        }
    }

    /**
     * Measure async execution time
     */
    suspend inline fun <T> measureTimeAsync(operation: String, block: suspend () -> T): T {
        val startTime = System.nanoTime()
        try {
            val result = block()
            val durationMs = (System.nanoTime() - startTime) / 1_000_000
            logger.debug("Performance: $operation took ${durationMs}ms")
            return result
        } catch (e: Exception) {
            val durationMs = (System.nanoTime() - startTime) / 1_000_000
            logger.error("Performance: $operation failed after ${durationMs}ms", e)
            throw e
        }
    }
}
