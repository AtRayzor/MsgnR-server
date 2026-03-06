package dev.timray.messager.components.messages

internal class KeyIndexMap() {
    private val _keyToIndexMap = mutableMapOf<String, Int>()
    private val _indexToKeyMap = mutableMapOf<Int, String>()

    fun add(key: String, index: Int) {
        _keyToIndexMap[key] = index
        _indexToKeyMap[index] = key
    }

    fun getKeyOrNull(index: Int) = _indexToKeyMap.getOrDefault(index, null)
    fun getIndexOrNull(key: String) = _keyToIndexMap.getOrDefault(key, null)
    fun get(index: Int) = _indexToKeyMap[index]
    fun get(key: String) = _keyToIndexMap[key]
}