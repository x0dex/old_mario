package org.mario.observers;

import org.mario.jade.GameObject;
import org.mario.observers.events.Event;

import java.util.List;
import java.util.ArrayList;

public class EventSystem {

  private static List<Observer> observers = new ArrayList<>();

  public static void addObserver(Observer observer) {
    observers.add(observer);
  }

  public static void notify(GameObject obj, Event event) {
    for (Observer observer : observers)
      observer.onNotify(obj, event);
  }
}
