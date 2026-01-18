package dev.panuszewski.endlesstodo.domain

import kotlin.time.Instant

class TodoSection(
    val id: TodoSectionId = TodoSectionId(),
    var name: String,
    val dateRange: DateRange? = null,
    val type: TodoSectionType,
    var nextSectionId: TodoSectionId? = null,
    items: List<TodoItem> = emptyList(),
    val createdAt: Instant? = null  // Optional - can be null for tests
) {
    private val _items: MutableList<TodoItem> = items.toMutableList()
    val items: List<TodoItem> get() = _items.toList()

    init {
        require(name.isNotBlank()) { "Name cannot be blank" }
        when (type) {
            TodoSectionType.DATE_BASED -> {
                requireNotNull(dateRange) { "DATE_BASED sections must have a dateRange" }
            }
            TodoSectionType.CUSTOM -> {
                require(dateRange == null) { "CUSTOM sections must not have a dateRange" }
            }
        }
    }

    val isEmpty: Boolean get() = _items.isEmpty()
    val completedCount: Int get() = _items.count { it.isCompleted }
    val totalCount: Int get() = _items.size
    val incompleteItems: List<TodoItem> get() = _items.filter { !it.isCompleted }
    val completedItems: List<TodoItem> get() = _items.filter { it.isCompleted }

    fun addItem(title: String) {
        val newItem = TodoItem(title = title)
        _items.add(0, newItem)
    }

    fun removeItem(index: Int) {
        if (index in _items.indices) {
            _items.removeAt(index)
        }
    }

    fun completeItem(index: Int) {
        if (index in _items.indices) {
            val item = _items.removeAt(index)
            val completedItem = item.complete()
            _items.add(completedItem)
        }
    }

    fun uncompleteItem(index: Int) {
        if (index in _items.indices) {
            val item = _items.removeAt(index)
            val uncompletedItem = item.uncomplete()
            _items.add(0, uncompletedItem)
        }
    }

    fun renameItem(index: Int, newTitle: String) {
        if (index in _items.indices) {
            _items[index] = _items[index].rename(newTitle)
        }
    }

    fun reorderItem(fromIndex: Int, toIndex: Int) {
        if (fromIndex !in _items.indices || toIndex !in _items.indices) return
        val item = _items[fromIndex]
        if (item.isCompleted) return

        val firstCompletedIndex = _items.indexOfFirst { it.isCompleted }
        val maxIncompleteIndex = if (firstCompletedIndex == -1) _items.lastIndex else firstCompletedIndex - 1
        if (toIndex > maxIncompleteIndex) return

        _items.removeAt(fromIndex)
        _items.add(toIndex, item)
    }

    fun placeRightAfter(sectionId: TodoSectionId) {
        require(sectionId != this.id) { "Cannot place section after itself" }
        require(sectionId != this.nextSectionId) { "Section is already right after this one" }
        nextSectionId = sectionId
    }

    fun removeSectionAfter() {
        nextSectionId = null
    }

    fun rename(newName: String) {
        require(newName.isNotBlank()) { "Name cannot be blank" }
        name = newName
    }

    companion object {
        fun dateBased(
            name: String,
            dateRange: DateRange,
            id: TodoSectionId = TodoSectionId(),
            createdAt: Instant? = null
        ) = TodoSection(
            id = id,
            name = name,
            dateRange = dateRange,
            type = TodoSectionType.DATE_BASED,
            createdAt = createdAt
        )

        fun custom(
            name: String,
            id: TodoSectionId = TodoSectionId(),
            createdAt: Instant? = null
        ) = TodoSection(
            id = id,
            name = name,
            dateRange = null,
            type = TodoSectionType.CUSTOM,
            createdAt = createdAt
        )
    }
}
