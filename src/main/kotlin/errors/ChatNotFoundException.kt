package errors

import java.lang.RuntimeException

class ChatNotFoundException(override val message: String) : RuntimeException(message)