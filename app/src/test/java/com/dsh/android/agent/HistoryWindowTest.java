package com.dsh.android.agent;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class HistoryWindowTest {

    private static ToolCall call(String id) {
        return new ToolCall(id, "lookup", "{}");
    }

    @Test
    public void keepsReversedParallelResultsOnlyWhenTheirAssistantFits() {
        ChatMessage request = ChatMessage.assistant(null, Arrays.asList(call("a"), call("b")));
        ChatMessage b = ChatMessage.tool("b", "second");
        ChatMessage a = ChatMessage.tool("a", "first");
        ChatMessage followUp = ChatMessage.user("Next");
        List<ChatMessage> history = Arrays.asList(ChatMessage.user("Look up both"), request, b, a, followUp);

        assertEquals(Arrays.asList(request, b, a, followUp), HistoryWindow.sanitize(history, 4));
        assertEquals(Arrays.asList(followUp), HistoryWindow.sanitize(history, 3));
        assertEquals(Arrays.asList(followUp), HistoryWindow.sanitize(history, 2));
    }

    @Test
    public void oneResultCannotAnswerTwoCallsWithTheSameId() {
        ChatMessage prompt = ChatMessage.user("Look up both");
        ChatMessage request = ChatMessage.assistant(null, Arrays.asList(call("a"), call("a")));
        ChatMessage result = ChatMessage.tool("a", "one result");
        ChatMessage followUp = ChatMessage.user("Next");

        assertEquals(Arrays.asList(prompt, followUp),
                HistoryWindow.sanitize(Arrays.asList(prompt, request, result, followUp), 4));
    }

    @Test
    public void skipsAnIncompleteGroupWithoutLosingTheNextValidOne() {
        ChatMessage incomplete = ChatMessage.assistant(null, Arrays.asList(call("a"), call("b")));
        ChatMessage partial = ChatMessage.tool("a", "partial");
        ChatMessage next = ChatMessage.assistant(null, Arrays.asList(call("a")));
        ChatMessage result = ChatMessage.tool("a", "complete");

        assertEquals(Arrays.asList(next, result),
                HistoryWindow.sanitize(Arrays.asList(incomplete, partial, next, result), 4));
    }
}
