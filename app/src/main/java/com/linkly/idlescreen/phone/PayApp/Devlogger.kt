package com.linkly.idlescreen.phone.PayApp

import android.app.Application
import android.util.Log

/**
 * DevLogger - A wrapper around Android's Log class for consistent logging across the application.
 */
object DevLogger {
    private const val DEFAULT_TAG = "DevLogger"
    @PublishedApi
    internal var _tag: String = DEFAULT_TAG

    /**
     * Initialize the logger with the application context.
     * @param application The Android application instance
     */
    @JvmStatic
    fun init(application: Application) {
        _tag = application.packageName ?: DEFAULT_TAG
    }

    /**
     * Log a debug message.
     * @param message The message to log
     */
    @JvmStatic
    fun debug(message: String) {
        Log.d(_tag, message)
    }

    /**
     * Log a debug message with format and arguments.
     * @param format The format string
     * @param args The arguments to format
     */
    @JvmStatic
    fun debug(format: String, vararg args: Any?) {
        Log.d(_tag, String.format(format, *args))
    }

    /**
     * Log a debug message using a lambda (lazy evaluation).
     * @param message Lambda that returns the message to log
     */
    @JvmStatic
    inline fun debug(message: () -> String) {
        if (Log.isLoggable(_tag, Log.DEBUG)) {
            Log.d(_tag, message())
        }
    }

    /**
     * Log an info message.
     * @param message The message to log
     */
    @JvmStatic
    fun info(message: String) {
        Log.i(_tag, message)
    }

    /**
     * Log an info message with format and arguments.
     * @param format The format string
     * @param args The arguments to format
     */
    @JvmStatic
    fun info(format: String, vararg args: Any?) {
        Log.i(_tag, String.format(format, *args))
    }

    /**
     * Log an info message using a lambda (lazy evaluation).
     * @param message Lambda that returns the message to log
     */
    @JvmStatic
    inline fun info(message: () -> String) {
        if (Log.isLoggable(_tag, Log.INFO)) {
            Log.i(_tag, message())
        }
    }

    /**
     * Log a warning message.
     * @param message The message to log
     */
    @JvmStatic
    fun warn(message: String) {
        Log.w(_tag, message)
    }

    /**
     * Log a warning message with format and arguments.
     * @param format The format string
     * @param args The arguments to format
     */
    @JvmStatic
    fun warn(format: String, vararg args: Any?) {
        Log.w(_tag, String.format(format, *args))
    }

    /**
     * Log a warning message using a lambda (lazy evaluation).
     * @param message Lambda that returns the message to log
     */
    @JvmStatic
    inline fun warn(message: () -> String) {
        if (Log.isLoggable(_tag, Log.WARN)) {
            Log.w(_tag, message())
        }
    }

    /**
     * Log an error message.
     * @param message The message to log
     */
    @JvmStatic
    fun error(message: String) {
        Log.e(_tag, message)
    }

    /**
     * Log an error message with format and arguments.
     * @param format The format string
     * @param args The arguments to format
     */
    @JvmStatic
    fun error(format: String, vararg args: Any?) {
        Log.e(_tag, String.format(format, *args))
    }

    /**
     * Log an error message using a lambda (lazy evaluation).
     * @param message Lambda that returns the message to log
     */
    @JvmStatic
    inline fun error(message: () -> String) {
        if (Log.isLoggable(_tag, Log.ERROR)) {
            Log.e(_tag, message())
        }
    }

    /**
     * Log an error message with an exception.
     * @param exception The exception to log
     * @param message Optional message (defaults to exception message)
     */
    @JvmStatic
    fun error(exception: Exception, message: String = exception.message ?: "Exception occurred") {
        Log.e(_tag, message, exception)
    }

    /**
     * Log a general message (defaults to debug level).
     * @param message The message to log
     */
    @JvmStatic
    fun log(message: String) {
        Log.d(_tag, message)
    }

    /**
     * Get the current log tag.
     * @return The current tag used for logging
     */
    @JvmStatic
    fun getTag(): String = _tag

    /**
     * Log levels enum for filtering and configuration.
     */
    enum class LogLevel {
        DEBUG,
        INFO,
        WARN,
        ERROR
    }
}
