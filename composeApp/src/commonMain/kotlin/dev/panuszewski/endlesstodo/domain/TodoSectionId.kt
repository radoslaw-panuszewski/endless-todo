package dev.panuszewski.endlesstodo.domain

import kotlin.jvm.JvmInline
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@JvmInline
value class TodoSectionId @OptIn(ExperimentalUuidApi::class) constructor(
    val value: String = Uuid.random().toString()
)
