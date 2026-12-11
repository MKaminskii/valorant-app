package com.mkaminskii.valorantagents.data

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/** Motivo de uma falha ao carregar os agentes, já sem detalhes de rede ou de biblioteca. */
sealed interface LoadError {
    /** Sem internet, servidor fora do ar ou tempo esgotado. */
    data object Network : LoadError

    /** A API respondeu com um código HTTP de erro (4xx ou 5xx). */
    data class Server(val httpCode: Int) : LoadError

    /** O JSON chegou, mas não pôde ser lido com os DTOs do app. */
    data object InvalidData : LoadError

    data object Unknown : LoadError
}

/** Exceção lançada pelo repositório quando não há dados da rede nem do cache para mostrar. */
class AgentsLoadException(val error: LoadError, cause: Throwable) : Exception(cause)

fun Throwable.toLoadError(): LoadError = when (this) {
    is HttpException -> LoadError.Server(code())
    is SerializationException -> LoadError.InvalidData
    is IOException -> LoadError.Network
    else -> LoadError.Unknown
}
