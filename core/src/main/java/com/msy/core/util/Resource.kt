package com.msy.core.util

sealed class Resource <T: Any> {
    data class Success<T: Any>(val data: T): Resource<T>()
    data class Error<T: Any>(val message: String, val data: T? = null): Resource<T>()
    class Loading<T: Any>: Resource<T>()
}

