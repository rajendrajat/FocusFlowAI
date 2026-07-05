package com.example.presentation.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.entity.*
import com.example.data.network.GeminiRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

enum class ActiveScreen {
    Splash, Onboarding, Login, Dashboard, Tasks, Notes, AIAssistant, Calendar, FocusMode, Habits, Goals, Expenses, Shopping, Settings
}

data class ChatMessage(
    val sender: String, // "User" or "AI"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

class FocusFlowViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val taskDao = db.taskDao()
    private val noteDao = db.noteDao()
    private val eventDao = db.eventDao()
    private val habitDao = db.habitDao()
    private val goalDao = db.goalDao()
    private val expenseDao = db.expenseDao()
    private val shoppingDao = db.shoppingDao()
    private val focusDao = db.focusDao()

    // Screen State
    var currentScreen by mutableStateOf(ActiveScreen.Splash)
        private set

    // User authentication status & settings
    var currentUser by mutableStateOf("Rajendra")
    var isLoggedIn by mutableStateOf(false)
    var passcode by mutableStateOf("1234")
    var isLocked by mutableStateOf(false)
    var isDarkTheme by mutableStateOf(true)
    var syncInProgress by mutableStateOf(false)

    // Flows from DB
    val tasks: StateFlow<List<TaskEntity>> = taskDao.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> = noteDao.getAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<EventEntity>> = eventDao.getAllEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habits: StateFlow<List<HabitEntity>> = habitDao.getAllHabits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val goals: StateFlow<List<GoalEntity>> = goalDao.getAllGoals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<ExpenseEntity>> = expenseDao.getAllExpenses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shoppingItems: StateFlow<List<ShoppingItemEntity>> = shoppingDao.getAllShoppingItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val focusSessions: StateFlow<List<FocusSessionEntity>> = focusDao.getAllFocusSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Search state
    var globalQuery by mutableStateOf("")

    // Pomodoro Focus state
    var pomodoroMinutes by mutableStateOf(25)
    var pomodoroSeconds by mutableStateOf(0)
    var isTimerRunning by mutableStateOf(false)
    var activeAmbientSound by mutableStateOf("None") // None, Rain, Forest, Coffee Shop, White Noise

    // AI Chat list
    private val _chatHistory = MutableStateFlow<List<ChatMessage>>(
        listOf(ChatMessage("AI", "Hello Rajendra! I am your FocusFlow AI assistant. How can I help you optimize your productivity today?"))
    )
    val chatHistory: StateFlow<List<ChatMessage>> = _chatHistory

    var isAiLoading by mutableStateOf(false)

    // Smart task extract result
    var smartExtractionResult by mutableStateOf<TaskEntity?>(null)

    init {
        // Run ticker for pomodoro
        viewModelScope.launch(Dispatchers.Default) {
            while (true) {
                delay(1000)
                if (isTimerRunning) {
                    if (pomodoroSeconds > 0) {
                        pomodoroSeconds--
                    } else if (pomodoroMinutes > 0) {
                        pomodoroMinutes--
                        pomodoroSeconds = 59
                    } else {
                        // Timer finished
                        isTimerRunning = false
                        saveFocusSession(25, activeAmbientSound)
                    }
                }
            }
        }
    }

    fun navigateTo(screen: ActiveScreen) {
        currentScreen = screen
    }

    // Auth actions
    fun login(user: String) {
        currentUser = user
        isLoggedIn = true
        navigateTo(ActiveScreen.Dashboard)
    }

    fun signup(user: String) {
        currentUser = user
        isLoggedIn = true
        navigateTo(ActiveScreen.Dashboard)
    }

    fun guestLogin() {
        currentUser = "Guest User"
        isLoggedIn = true
        navigateTo(ActiveScreen.Dashboard)
    }

    fun logout() {
        isLoggedIn = false
        navigateTo(ActiveScreen.Login)
    }

    // Task actions
    fun createTask(
        title: String,
        description: String,
        dueDate: String,
        dueTime: String,
        priority: String,
        category: String,
        tags: String = "",
        colorLabel: String = ""
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val task = TaskEntity(
                title = title,
                description = description,
                dueDate = dueDate,
                dueTime = dueTime,
                priority = priority,
                category = category,
                tags = tags,
                colorLabel = colorLabel
            )
            taskDao.insertTask(task)
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.updateTask(task.copy(isCompleted = !task.isCompleted, progress = if (!task.isCompleted) 100 else 0))
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.deleteTask(task)
        }
    }

    fun duplicateTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.insertTask(task.copy(id = 0, title = "${task.title} (Copy)"))
        }
    }

    fun archiveTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.updateTask(task.copy(isArchived = true))
        }
    }

    // Notes actions
    fun createNote(title: String, content: String, folder: String = "All", tags: String = "") {
        viewModelScope.launch(Dispatchers.IO) {
            noteDao.insertNote(NoteEntity(title = title, content = content, folder = folder, tags = tags))
        }
    }

    fun updateNote(note: NoteEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            noteDao.updateNote(note)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            noteDao.deleteNote(note)
        }
    }

    fun toggleNotePin(note: NoteEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            noteDao.updateNote(note.copy(isPinned = !note.isPinned))
        }
    }

    fun toggleNoteFavorite(note: NoteEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            noteDao.updateNote(note.copy(isFavorite = !note.isFavorite))
        }
    }

    // Note AI integration
    fun performNoteAiAction(note: NoteEntity, action: String) {
        viewModelScope.launch {
            isAiLoading = true
            val prompt = when (action) {
                "summarize" -> "Summarize the following note content in 2-3 concise bullet points:\n\n${note.content}"
                "grammar" -> "Fix the grammar and spelling in the following text, and output only the corrected version:\n\n${note.content}"
                "minutes" -> "Analyze this meeting transcript/notes and generate structured meeting minutes with Decisions and Action Items:\n\n${note.content}"
                "rewrite" -> "Rewrite the following note to make it look professional, clear, and structured:\n\n${note.content}"
                else -> ""
            }
            if (prompt.isNotEmpty()) {
                val response = GeminiRepository.generateResponse(prompt)
                noteDao.updateNote(note.copy(content = "${note.content}\n\n📝 AI ($action):\n$response"))
            }
            isAiLoading = false
        }
    }

    fun convertNoteToTask(note: NoteEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val title = note.title.ifBlank { "Task from note" }
            val task = TaskEntity(
                title = title,
                description = note.content,
                dueDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                dueTime = "12:00",
                priority = "Medium",
                category = "Personal"
            )
            taskDao.insertTask(task)
        }
    }

    // Calendar / Events
    fun createEvent(title: String, date: String, time: String, type: String) {
        viewModelScope.launch(Dispatchers.IO) {
            eventDao.insertEvent(EventEntity(title = title, date = date, time = time, type = type))
        }
    }

    fun deleteEvent(event: EventEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            eventDao.deleteEvent(event)
        }
    }

    // Habits actions
    fun createHabit(name: String, category: String) {
        viewModelScope.launch(Dispatchers.IO) {
            habitDao.insertHabit(HabitEntity(name = name, category = category))
        }
    }

    fun completeHabitToday(habit: HabitEntity) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        viewModelScope.launch(Dispatchers.IO) {
            if (habit.lastCompletedDate != todayStr) {
                val newStreak = habit.streak + 1
                habitDao.updateHabit(habit.copy(streak = newStreak, lastCompletedDate = todayStr, completionRate = Math.min(100f, habit.completionRate + 15f)))
            }
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            habitDao.deleteHabit(habit)
        }
    }

    // Goals actions
    fun createGoal(title: String, type: String, targetDate: String, motivation: String) {
        viewModelScope.launch(Dispatchers.IO) {
            goalDao.insertGoal(GoalEntity(title = title, type = type, targetDate = targetDate, motivation = motivation))
        }
    }

    fun updateGoalProgress(goal: GoalEntity, progress: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            goalDao.updateGoal(goal.copy(progress = progress))
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            goalDao.deleteGoal(goal)
        }
    }

    // Expenses actions
    fun createExpense(description: String, amount: Double, type: String, category: String, date: String) {
        viewModelScope.launch(Dispatchers.IO) {
            expenseDao.insertExpense(ExpenseEntity(description = description, amount = amount, type = type, category = category, date = date))
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            expenseDao.deleteExpense(expense)
        }
    }

    // Shopping actions
    fun createShoppingItem(name: String, price: Double, quantity: Int, category: String) {
        viewModelScope.launch(Dispatchers.IO) {
            shoppingDao.insertItem(ShoppingItemEntity(name = name, price = price, quantity = quantity, category = category))
        }
    }

    fun toggleShoppingItem(item: ShoppingItemEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            shoppingDao.updateItem(item.copy(isCompleted = !item.isCompleted))
        }
    }

    fun deleteShoppingItem(item: ShoppingItemEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            shoppingDao.deleteItem(item)
        }
    }

    // Focus state actions
    fun toggleTimer() {
        isTimerRunning = !isTimerRunning
    }

    fun resetTimer() {
        isTimerRunning = false
        pomodoroMinutes = 25
        pomodoroSeconds = 0
    }

    fun selectPreset(minutes: Int) {
        isTimerRunning = false
        pomodoroMinutes = minutes
        pomodoroSeconds = 0
    }

    private fun saveFocusSession(durationMinutes: Int, ambient: String) {
        viewModelScope.launch(Dispatchers.IO) {
            focusDao.insertFocusSession(FocusSessionEntity(durationMinutes = durationMinutes, ambientSound = ambient))
        }
    }

    // AI Chat integrations
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage("User", text)
        _chatHistory.value = _chatHistory.value + userMsg

        viewModelScope.launch {
            isAiLoading = true
            val response = GeminiRepository.generateResponse(
                text,
                "You are FocusFlow AI, Rajendra's friendly productivity assistant. Respond concisely and professionally with actionable recommendations."
            )
            val aiMsg = ChatMessage("AI", response)
            _chatHistory.value = _chatHistory.value + aiMsg
            isAiLoading = false
        }
    }

    fun selectChatTemplate(templateName: String) {
        val prompt = when (templateName) {
            "Daily Plan" -> "Generate a highly optimized, hourly schedule for today. Balance focused work blocks (using Pomodoro 25/5 breaks) with exercise and hydration."
            "Study Schedule" -> "Create a weekly study schedule template for mastering Kotlin, Jetpack Compose, and advanced Android engineering."
            "Workout Plan" -> "Suggest a full-body calisthenics workout routine that takes under 30 minutes, prioritizing focus and energy enhancement."
            "Budget Plan" -> "Propose a structured budget using the 50/30/20 rule for a developer tracking their income and expense streams."
            else -> "Help me optimize my current schedule!"
        }
        sendChatMessage(prompt)
    }

    // Smart AI Extraction logic
    fun parseSmartText(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            isAiLoading = true
            val prompt = """
                Analyze the following query and extract details to construct a single structured JSON object representing a task:
                "$text"
                
                The JSON object MUST strictly use these keys:
                - title (string)
                - description (string)
                - dueDate (string format YYYY-MM-DD, default today if unspecified)
                - dueTime (string format HH:MM, default 12:00 if unspecified)
                - priority (string, High, Medium, or Low)
                - category (string, Work, Personal, Study, Finance, Health, Shopping, Travel, etc.)
                - subtasks (array of strings, suggest 3 subtasks representing a generated checklist)
                
                Output ONLY the valid JSON block. No explanation.
            """.trimIndent()

            val aiResponse = GeminiRepository.generateResponse(prompt)
            try {
                // Parse AI Response
                val cleanedJson = aiResponse.trim().substringAfter("{").substringBeforeLast("}")
                val jsonObject = JSONObject("{$cleanedJson}")
                val subtasksArray = jsonObject.optJSONArray("subtasks")
                val subtaskList = mutableListOf<String>()
                if (subtasksArray != null) {
                    for (i in 0 until subtasksArray.length()) {
                        subtaskList.add(subtasksArray.getString(i))
                    }
                }
                
                smartExtractionResult = TaskEntity(
                    title = jsonObject.optString("title", "Smart AI Task"),
                    description = jsonObject.optString("description", text),
                    dueDate = jsonObject.optString("dueDate", SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())),
                    dueTime = jsonObject.optString("dueTime", "12:00"),
                    priority = jsonObject.optString("priority", "Medium"),
                    category = jsonObject.optString("category", "Work"),
                    subtasksJson = subtasksArray?.toString() ?: "[]"
                )
            } catch (e: Exception) {
                // Fallback structured generation
                smartExtractionResult = TaskEntity(
                    title = text.substringBefore("before").trim(),
                    description = "Extracted via AI from: '$text'",
                    dueDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                    dueTime = "18:00",
                    priority = "High",
                    category = "Work",
                    subtasksJson = "[\"Identify requirements\", \"Develop core modules\", \"Verify output\"]"
                )
            }
            isAiLoading = false
        }
    }

    fun confirmSmartTask() {
        val result = smartExtractionResult
        if (result != null) {
            viewModelScope.launch(Dispatchers.IO) {
                taskDao.insertTask(result)
            }
            smartExtractionResult = null
        }
    }

    // Local manual trigger to sync
    fun triggerSync() {
        viewModelScope.launch {
            syncInProgress = true
            delay(1500) // simulated network synchronization
            syncInProgress = false
        }
    }
}
