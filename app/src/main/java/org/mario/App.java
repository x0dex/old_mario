package org.mario;

import org.mario.jade.Window;

public class App { 
    
    public String getGreeting() {
        return "MARIO";
    }

    public static void main(String[] args) {
        System.out.println(new App().getGreeting());
        Window window = Window.get();
        window.run();
    }
}
