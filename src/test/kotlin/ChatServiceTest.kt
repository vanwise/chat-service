import errors.ChatNotFoundException
import errors.MessageNotFoundException
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.UUID

class ChatServiceTest {
    private val firstUserId = UUID.randomUUID()
    private val secondUserId = UUID.randomUUID()

    @BeforeEach
    fun clearBeforeTest() {
        ChatService.clear()
    }

    @Test
    fun getUnreadChatsCountShouldReturnCorrectCount() {
        ChatService.createChat(firstUserId, "Cool message")
        ChatService.createChat(firstUserId, "Cool message 2")
        assertEquals(2, ChatService.getUnreadChatsCount())
    }

    @Test
    fun getChatsShouldReturnCorrectChats() {
        val createdChat = ChatService.createChat(firstUserId, "Cool message")
        assertEquals(listOf(createdChat), ChatService.getChats())
    }

    @Test
    fun getLastChatsMessagesShouldReturnCorrectMessages() {
        ChatService.createMessage(firstUserId, "First")
        val firstMessage = ChatService.createMessage(firstUserId, "First")
        val secondMessage = ChatService.createMessage(secondUserId, "Second")
        assertEquals(listOf(firstMessage, secondMessage), ChatService.getLastChatsMessages())
    }

    @Test
    fun getChatMessagesShouldReturnTwoMessagesAndReadThose() {
        ChatService.createMessage(firstUserId, "First")

        val firstMessage = ChatService.createMessage(secondUserId, "Second")
        val secondMessage = ChatService.createMessage(secondUserId, "Second2")
        ChatService.createMessage(secondUserId, "Second3")

        assertEquals(
            listOf(firstMessage.copy(wasRead = true), secondMessage.copy(wasRead = true)),
            ChatService.getChatMessages(secondUserId, 2)
        )
    }

    @Test
    fun getChatMessagesShouldThrowChatNotFoundException() {
        assertThrows(ChatNotFoundException::class.java) {
            ChatService.getChatMessages(secondUserId, 2)
        }
    }

    @Test
    fun deleteMessageShouldCorrectDeleted() {
        val firstMessage = ChatService.createMessage(firstUserId, "First")
        val secondMessage = ChatService.createMessage(firstUserId, "Second")

        ChatService.deleteMessage(firstMessage.chatId, firstMessage.id)
        assertEquals(secondMessage, ChatService.getChatById(secondMessage.chatId).messages[0])
    }

    @Test
    fun deleteMessageShouldDeleteEmptyChat() {
        val firstMessage = ChatService.createMessage(firstUserId, "First")
        val firstChat = ChatService.getChatById(firstMessage.chatId)
        val secondMessage = ChatService.createMessage(secondUserId, "Second")

        ChatService.deleteMessage(secondMessage.chatId, secondMessage.id)
        assertEquals(listOf(firstChat), ChatService.getChats())
    }

    @Test
    fun deleteMessageShouldThrowMessageNotFoundException() {
        assertThrows(MessageNotFoundException::class.java) {
            val message = ChatService.createMessage(firstUserId, "First")
            ChatService.deleteMessage(message.chatId, firstUserId)
        }
    }

    @Test
    fun deleteChatShouldCorrectDeleted() {
        val firstMessage = ChatService.createMessage(firstUserId, "First")
        val firstChat = ChatService.getChatById(firstMessage.chatId)
        val secondMessage = ChatService.createMessage(secondUserId, "Second")

        ChatService.deleteChat(secondMessage.chatId)
        assertEquals(listOf(firstChat), ChatService.getChats())
    }

    @Test
    fun deleteChatShouldThrowChatNotFoundException() {
        assertThrows(ChatNotFoundException::class.java) {
            ChatService.deleteChat(firstUserId)
        }
    }

    @Test
    fun getChatByIdShouldThrowChatNotFoundException() {
        assertThrows(ChatNotFoundException::class.java) {
            ChatService.getChatById(firstUserId)
        }
    }
}