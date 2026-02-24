import errors.ChatNotFoundException
import errors.MessageNotFoundException
import java.util.UUID

object ChatService {
    private val chats = mutableListOf<Chat>()

    fun createMessage(userId: UUID, text: String): Message {
        val chatIndex = chats.indexOfFirst { it.userId == userId }

        return if (chatIndex < 0) {
            createChat(userId, text).messages[0]
        } else {
            val chat = chats[chatIndex]
            val newMessage = Message(id = generateId(), chatId = chat.id, wasRead = false, text = text)

            chats[chatIndex] = chat.copy(messages = chat.messages.plus((newMessage)))
            newMessage
        }
    }

    fun deleteMessage(chatId: UUID, messageId: UUID) {
        val chatIndex = getChatIndex(chatId)
        val chat = chats[chatIndex]
        val newMessages = chat.messages.toMutableList()
        val wasMessageDeleted = newMessages.removeIf { it.id == messageId }

        if (!wasMessageDeleted) {
            throw MessageNotFoundException("Сообщение с id $messageId не найдено")
        }

        if (newMessages.isEmpty()) {
            chats.remove(chat)
        } else {
            chats[chatIndex] = chat.copy(messages = newMessages)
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

    fun getChatById(chatId: UUID) = chats[getChatIndex(chatId)]

    fun getLastChatsMessages() = chats.map { it.messages.last() }

    fun getChatMessages(userId: UUID, messageCount: Int): List<Message> {
        val messages = chats.find { it.userId == userId }?.messages?.take(messageCount)

        if (messages == null) {
            throw ChatNotFoundException("Чат с собеседником $userId не найден")
        }

        return readMessages(messages, messages[0].chatId)
    }

    fun getUnreadChatsCount() = chats.fold(0) { acc, chat ->
        if (chat.messages.all { it.wasRead }) acc else acc + 1
    }

    private fun readMessages(messages: List<Message>, chatId: UUID): List<Message> {
        val chatIndex = getChatIndex(chatId)
        val readedMessages = mutableListOf<Message>()
        val newMessages = chats[chatIndex].messages.toMutableList()

        messages.forEach { message ->
            val messageIndex = newMessages.indexOfFirst { it.id == message.id }
            newMessages[messageIndex] = newMessages[messageIndex].copy(wasRead = true)
            readedMessages += newMessages[messageIndex]
        }

        return readedMessages
    }

    private fun generateId() = UUID.randomUUID()

    private fun getChatIndex(chatId: UUID): Int {
        val chatIndex = chats.indexOfFirst { it.id == chatId }
        if (chatIndex < 0) {
            throw ChatNotFoundException("Чат с id $chatId не найден")
        }
        return chatIndex
    }

    fun clear() = chats.clear()
}