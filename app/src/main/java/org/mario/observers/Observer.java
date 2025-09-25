package org.mario.observers;

import org.mario.jade.GameObject;
import org.mario.observers.events.Event;

public interface Observer {
  void onNotify(GameObject object, Event event);
}
