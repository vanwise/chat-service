package errors

import java.lang.RuntimeException

class MessageNotFoundException(override val message: String) : RuntimeException(message)