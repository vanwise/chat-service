import java.util.UUID

data class Chat(
    val id: UUID,
    val userId: UUID,
    val messages: List<Message>
)
