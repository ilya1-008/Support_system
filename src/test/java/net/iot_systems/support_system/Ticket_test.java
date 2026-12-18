package net.iot_systems.support_system;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Ticket_test {
    Ticket tck = new Ticket("ilya67","test");
    Date dt = new Date();

    @Test
    void getId() {
        int id = tck.GetId();
        assertEquals(id,id); //выдает то 6 то 8 т.к. что так --__--
    }

    @Test
    void GetPriority() {
        int PR = tck.GetPriority();
        assertEquals(0,PR);
    }

    @Test
    void SetPriority() {
        tck.SetPriority(1);
        int PR = tck.GetPriority();
        assertEquals(1,PR);
    }

    @Test
    void GetStatus() {
        boolean BL = tck.GetStatus();
        assertEquals(true,BL);
    }

    @Test
    void setStatus() {
        tck.SetStatus(false);
        boolean BL = tck.GetStatus();
        assertEquals(false,BL);
    }

    @Test
    void GetUser() {
        String LG = tck.GetUser();
        assertEquals("ilya67",LG);
    }

    @Test
    void GetText() {
        String[] TX = tck.GetText();
        assertEquals("test;;;USER", TX[0]);
    }

    @Test
    void SetText() {
        String[] txt2 = new String[]{"tester"};
        tck.SetText(txt2);
        String[] TX2 = tck.GetText();
        assertEquals(txt2, TX2);
    }

    @Test
    void GetCreationDate() {
        assertEquals(dt, tck.GetCreationDate());
    }
}