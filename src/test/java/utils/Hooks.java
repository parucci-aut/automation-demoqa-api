package utils;

import io.cucumber.java.After;
import io.cucumber.java.Before;

public class Hooks {
    @Before
    public void beforeScenario() {
        System.out.println("\n===== Iniciando cenário =====");
    }

    @After
    public void afterScenario() {
        System.out.println("===== Cenário finalizado =====\n");
    }
}
