package com.vctcn;

import com.vctcn.entity.MatchEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MatchEntityTest {

    @Test
    void statusTextShouldMatchStatus() {
        MatchEntity match = new MatchEntity();
        match.setStatus(0);
        assertEquals("未开始", match.getStatusText());
        match.setStatus(1);
        assertEquals("进行中", match.getStatusText());
        match.setStatus(2);
        assertEquals("已结束", match.getStatusText());
    }
}
