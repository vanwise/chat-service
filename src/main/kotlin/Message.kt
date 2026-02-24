import java.util.UUID

data class Message(
    val id: UUID,
    val chatId: UUID,
    val wasRead: Boolean,
    val text: String
)
