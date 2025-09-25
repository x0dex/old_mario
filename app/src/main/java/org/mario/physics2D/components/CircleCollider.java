package org.mario.physics2D.components;

import org.mario.components.Component;

public class CircleCollider extends Collider {
  private float radius = 1f;

  public float getRadius()        { return radius; }
  public void  setRadius(float r) { radius = r;    }
}
