import errors.ChatNotFoundException
import errors.MessageNotFoundException
import java.util.UUID

object ChatService {
    private val chats = mutableListOf<Chat>()

    fun createMessage(userId: UUID, text: String) =
        chats.withIndex()
            .singleOrNull { it.value.userId == userId }
            ?.let { (index, chat) ->
                val newMessage = Message(id = generateId(), chatId = chat.id, wasRead = false, text = text)
                chats[index] = chat.copy(messages = chat.messages.plus(newMessage))
                newMessage
            }
            ?: createChat(userId, text).messages[0]

    fun deleteMessage(chatId: UUID, messageId: UUID) {
        getChatWithIndex(chatId).also { (index, chat) ->
            chat.messages.toMutableList()
                .apply {
                    removeIf { it.id == messageId }
                            || throw MessageNotFoundException("Сообщение с id $messageId не найдено")
                }
                .takeIf { it.isNotEmpty() }
                ?.also { chats[index] = chat.copy(messages = it) }
                ?: chats.remove(chat)
        }
    }

    fun createChat(userId: UUID, messageText: String): Chat {
        val chatId = generateId()
        val message = Message(id = generateId(), chatId = chatId, wasRead = false, text = messageText)

        chats += Chat(id = chatId, userId = userId, messages = listOf(message))
        return chats.last()
    }

    fun deleteChat(chatId: UUID) =
        chats.removeIf { it.id == chatId } || throw ChatNotFoundException("Чат с id $chatId не найден")

    fun getChats(): List<Chat> = chats

    fun getChatById(chatId: UUID) = getChatWithIndex(chatId).value

    fun getLastChatsMessages() = chats.map { it.messages.last() }

    fun getChatMessages(userId: UUID, messageCount: Int) =
        chats.singleOrNull { it.userId == userId }
            .let { it?.messages ?: throw ChatNotFoundException("Чат с собеседником $userId не найден") }
            .take(messageCount)
            .let { readMessages(it, it[0].chatId) }

    fun getUnreadChatsCount() = chats.fold(0) { acc, chat ->
        if (chat.messages.all { it.wasRead }) acc else acc + 1
    }

    private fun readMessages(messages: List<Message>, chatId: UUID) =
        getChatWithIndex(chatId).let { (index, chat) ->
            messages.map { it.copy(wasRead = true) }
                .also { readedMessages ->
                    val messages = chat.messages.map { message ->
                        if (readedMessages.any { it.id === message.id }) message.copy(wasRead = true)
                        else message
                    }
                    chats[index] = chat.copy(messages = messages)
                }
        }

    private fun generateId() = UUID.randomUUID()

    private fun getChatWithIndex(chatId: UUID) =
        chats.withIndex()
            .singleOrNull { it.value.id == chatId }
            ?: throw ChatNotFoundException("Чат с id $chatId не найден")

    fun clear() = chats.clear()
}