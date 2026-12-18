package net.iot_systems.support_system;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class Slave_ControllerTest {
    Ticket tck = new Ticket("ilya67", "Не работает автозапуск дизельного генератора");

    @Test
    void getLogin() {
        String lgn = tck.GetUser();
        assertEquals("ilya67",lgn);
    }

    @Test
    void getTicket() {
        String[] ticket2 = tck.GetText();
        assertEquals("[Не работает автозапуск дизельного генератора;;;USER]", Arrays.toString(ticket2));
    }


}