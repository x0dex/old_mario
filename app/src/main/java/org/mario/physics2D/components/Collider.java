package org.mario.physics2D.components;

import org.joml.Vector2f;
import org.mario.components.Component;

public abstract class Collider extends Component {
  protected Vector2f offset     =  new Vector2f();
  public    Vector2f getOffset()  { return offset; }
} 
