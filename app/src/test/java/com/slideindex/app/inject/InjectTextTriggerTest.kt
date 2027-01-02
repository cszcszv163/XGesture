package com.slideindex.app.inject

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InjectTextTriggerTest {

    private fun entry(trigger: String) = InjectTextEntry(
        id = "e1",
        groupId = "g1",
        name = "e1",
        content = "x",
        triggerWords = trigger,
    )

    @Test
    fun matchesLiteralAndRegexTriggers() {
        assertTrue(InjectTextTrigger.matches(entry("abc"), "xxabcxx"))
        assertFalse(InjectTextTrigger.matches(entry("abc"), "xxabxx"))
        assertTrue(InjectTextTrigger.matches(entry("\\d+"), "abc123"))
        assertTrue(InjectTextTrigger.matches(entry("("), "x(y")) // 非法正则按普通子串匹配
    }

    @Test
    fun matchingEntriesSkipsBlankTriggersAndEmptyInput() {
        val entries = listOf(
            entry("ab").copy(id = "a"),
            entry("").copy(id = "b"),
            entry("cd").copy(id = "c"),
        )
        assertEquals(listOf("a", "c"), InjectTextTrigger.matchingEntries(entries, "abcd").map { it.id })
        assertTrue(InjectTextTrigger.matchingEntries(entries, "").isEmpty())
    }


    @Test
    fun groupRegexTriggerIsFoundForClearing() {
        val group = InjectTextGroup(id = "g1", name = "g", triggerWords = "/t\\d+")
        val item = InjectTextEntry(
            id = "e1",
            groupId = "g1",
            name = "n",
            content = "x",
        )
        val input = "hello /t42"
        val matches = InjectTextTrigger.matchingEntriesAtCursor(
            listOf(item), listOf(group), emptyList(), input, input.length,
        )
        assertEquals(listOf("e1"), matches.map { it.id })
        val trigger = InjectTextTrigger.findNearestTriggerForEntry(
            item, listOf(group), emptyList(), input, input.length,
        )
        assertEquals("/t42", trigger?.text)
    }

    @Test
    fun parentTagTriggerIsFoundForClearing() {
        val parent = InjectTextTag(id = "t1", groupId = "g1", name = "p", triggerWords = "/p\\d+")
        val child = InjectTextTag(id = "t2", groupId = "g1", parentId = "t1", name = "c")
        val item = InjectTextEntry(
            id = "e1",
            groupId = "g1",
            tagId = "t2",
            name = "n",
            content = "x",
        )
        val input = "hello /p42"
        val matches = InjectTextTrigger.matchingEntriesAtCursor(
            listOf(item), emptyList(), listOf(parent, child), input, input.length,
        )
        assertEquals(listOf("e1"), matches.map { it.id })
        val trigger = InjectTextTrigger.findNearestTriggerForEntry(
            item, emptyList(), listOf(parent, child), input, input.length,
        )
        assertEquals("/p42", trigger?.text)
    }

}
