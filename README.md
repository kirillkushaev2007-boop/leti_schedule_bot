```mermaid
classDiagram
    direction TB

    class TelegramLongPollingBot {
        <<external>>
    }
    class TelegramBotsApi {
        <<external>>
    }
    class Clock {
        <<external>>
    }
    class HttpClient {
        <<external>>
    }
    class Gson {
        <<external>>
    }

    class ScheduleBotApplication {
        +main(String[] args)$ void
    }

    class BotRegistrationConfig {
        +telegramBotsApi(ScheduleTelegramBot bot) TelegramBotsApi
        +systemClock() Clock
    }

    class ScheduleTelegramBot {
        -String username
        -String token
        -CommandDispatcher dispatcher
        +getBotUsername() String
        +getBotToken() String
        +onUpdateReceived(Update update) void
        -reply(Long chatId, String text) void
    }

    class CommandDispatcher {
        -Map~String, BotCommand~ registry
        -ReplyTemplates templates
        +dispatch(String messageText) String
    }

    class BotCommand {
        <<interface>>
        +trigger() String
        +execute(List~String~ arguments) String
    }

    class StartCommand {
        -ReplyTemplates templates
        +trigger() String
        +execute(List~String~ arguments) String
    }

    class GroupScopedCommand {
        <<abstract>>
        #TimetableService timetable
        #AcademicCalendar calendar
        #ReplyTemplates templates
        +execute(List~String~ arguments) String
        #respond(String group)* String
    }

    class NextLessonCommand {
        +trigger() String
        #respond(String group) String
    }

    class TomorrowCommand {
        +trigger() String
        #respond(String group) String
    }

    class WeekOverviewCommand {
        -int DAYS_IN_WEEK$
        +trigger() String
        #respond(String group) String
    }

    class TimetableService {
        -HttpClient httpClient
        -Gson gson
        -JsonObject snapshot
        -long snapshotTakenAt
        +hasGroup(String group) boolean
        +sessionsFor(String group, int daySlot, WeekParity parity) List~ClassSession~
        -loadSnapshot() JsonObject
        -toSession(JsonObject node) ClassSession
    }

    class AcademicCalendar {
        -Clock clock
        +currentParity() WeekParity
        +todaySlot() int
        +tomorrowSlot() int
        +currentTime() LocalTime
    }

    class ReplyTemplates {
        +welcome() String
        +unknownCommand() String
        +groupRequired(String command) String
        +groupNotFound(String group) String
        +failure(String details) String
        +nextSession(String group, ClassSession session) String
        +noMoreToday() String
        +tomorrow(String group, List~ClassSession~ sessions) String
        +freeTomorrow() String
        +weekHeader(String group) String
        +daySection(int daySlot, List~ClassSession~ sessions) String
    }

    class ClassSession {
        <<record>>
        -String startTime
        -String endTime
        -String title
        -String room
        -String teacher
        -int weekCode
        +hasRoom() boolean
        +hasTeacher() boolean
        +startsAfter(LocalTime moment) boolean
    }

    class WeekParity {
        <<enumeration>>
        ODD
        EVEN
        +apiCode() int
        +of(LocalDate date)$ WeekParity
    }

    ScheduleTelegramBot --|> TelegramLongPollingBot
    StartCommand ..|> BotCommand
    GroupScopedCommand ..|> BotCommand
    NextLessonCommand --|> GroupScopedCommand
    TomorrowCommand --|> GroupScopedCommand
    WeekOverviewCommand --|> GroupScopedCommand

    TimetableService *-- HttpClient
    TimetableService *-- Gson

    ScheduleTelegramBot o-- CommandDispatcher
    CommandDispatcher o-- BotCommand
    CommandDispatcher o-- ReplyTemplates
    StartCommand o-- ReplyTemplates
    GroupScopedCommand o-- TimetableService
    GroupScopedCommand o-- AcademicCalendar
    GroupScopedCommand o-- ReplyTemplates
    AcademicCalendar o-- Clock

    BotRegistrationConfig ..> ScheduleTelegramBot
    BotRegistrationConfig ..> TelegramBotsApi
    BotRegistrationConfig ..> Clock
    TimetableService ..> ClassSession
    TimetableService ..> WeekParity
    AcademicCalendar ..> WeekParity
    ReplyTemplates ..> ClassSession
    ```
