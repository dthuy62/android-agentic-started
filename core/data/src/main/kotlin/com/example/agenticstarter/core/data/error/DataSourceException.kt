package com.example.agenticstarter.core.data.error

import com.example.agenticstarter.core.common.error.DataSourceError
import java.io.IOException

/**
 * Carries a meaning decided early, for example by an OkHttp interceptor that knows a token refresh failed.
 * It is an [IOException] because OkHttp turns any other exception thrown by an interceptor into a crash.
 */
class DataSourceException(val error: DataSourceError) : IOException(error.code, error.cause)
