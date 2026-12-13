package ec.edu.bibliosec.network

class ApiException(
    val statusCode: Int,
    message: String
) : Exception(message)