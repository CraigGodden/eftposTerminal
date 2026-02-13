package com.linkly.idlescreen.phone.modules.purchase.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

abstract class BaseViewModel<State : UiState, Event : UiEvent, Effect : UiEffect> : ViewModel() {
    // Create Initial State of View
    private val initialState: State by lazy { createInitialState() }

    abstract fun createInitialState(): State

    // Get Current State
    val currentState: State
        get() = uiState.value

    private val _uiState: MutableStateFlow<State> = MutableStateFlow(initialState)
    val uiState = _uiState.asStateFlow()

    private val _event: MutableSharedFlow<Event> = MutableSharedFlow()
    val event = _event.asSharedFlow()

    private val _effect: Channel<Effect> = Channel()
    val effect = _effect.receiveAsFlow()

    init {
        subscribeEvents()
    }

    /**
     * Set new Event
     */
    fun setEvent(event: Event) {
        val newEvent = event
        viewModelScope.launch { _event.emit(newEvent) }
    }

    /**
     * Set new Ui State
     */
    protected fun setState(reduce: State.() -> State) {
        val newState = currentState.reduce()
        _uiState.value = newState
    }

    /**
     * Set new Effect
     */
    protected fun setEffect(builder: () -> Effect) {
        val effectValue = builder()
        viewModelScope.launch { _effect.send(effectValue) }
    }

    /**
     * Start listening to Event
     */
    private fun subscribeEvents() {
        viewModelScope.launch {
            event.collect {
                handleEvent(it)
            }
        }
    }

    /**
     * Allows child classes to update the state safely using the copy pattern.
     * This will emit a new state derived from the current one.
     */
    protected fun updateState(reducer: State.() -> State) {
        _uiState.value = _uiState.value.reducer()
    }

    /**
     * Handle each event
     */
    protected abstract fun handleEvent(event: Event)


    /**
     * Handle keypress timeout
     */
    private val userActivity = MutableSharedFlow<Unit>(extraBufferCapacity = 64)
    private val timerEnabled = MutableStateFlow(false)

    protected val _timeout = MutableStateFlow(30.seconds)
    val timeout: StateFlow<Duration> = _timeout

    @OptIn(ExperimentalCoroutinesApi::class)
    protected fun idleTimeout(
        timeout: StateFlow<Duration>,
        startArmed: Boolean = true,
        fireOnce: Boolean = true,
    ): Flow<Unit> =
        timerEnabled.flatMapLatest { on ->
            if (!on) {
                emptyFlow()
            } else {
                // Changing timeout cancels & restarts the countdown
                val resets =
                    merge(
                        userActivity,
                        timeout.drop(1).map { Unit },
                    ).let { src -> if (startArmed) src.onStart { emit(Unit) } else src }

                resets.transformLatest {
                    val t = timeout.value
                    if (fireOnce) {
                        delay(t)
                        emit(Unit)
                    } else {
                        while (currentCoroutineContext().isActive) {
                            delay(t)
                            emit(Unit)
                        }
                    }
                }
            }
        }

    /**
     * Enables or disables the idle-timeout gate used by the [IdleTimeoutUseCase].
     *
     * When [on] is `true`, the timer is (re)armed immediately by posting a synthetic
     * user-activity event via [onUserActivity]. When `false`, the gate prevents any
     * expiry emissions from the use case (i.e., the screen won't auto-navigate).
     *
     * Typical usage:
     * - Call with `true` when the screen becomes visible/started.
     * - Call with `false` when the screen is stopped/hidden.
     *
     * @param on `true` to enable (arm) the timer; `false` to disable it.
     */
    fun setTimerEnabled(on: Boolean) {
        timerEnabled.value = on
        if (on) onUserActivity() // re-arm immediately
    }

    /**
     * Reports a single "user activity" tick to the ViewModel.
     *
     * Each call resets the idle-timeout countdown (cancel + restart) in the
     * [IdleTimeoutUseCase]. Safe to call from UI callbacks such as clicks,
     * pointer/scroll events, key events, and text changes.
     *
     * Implementation detail: uses [MutableSharedFlow.tryEmit] for a non-suspending,
     * fire-and-forget signal. If the flow’s buffer is full, the event may be dropped;
     * for guaranteed delivery, emit from a coroutine:
     *
     *    viewModelScope.launch { userActivity.emit(Unit) }
     */
    fun onUserActivity() {
        userActivity.tryEmit(Unit)
    }

}
