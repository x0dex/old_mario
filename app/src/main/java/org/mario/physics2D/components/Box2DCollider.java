package org.mario.physics2D.components;

import org.mario.renderer.DebugDraw;
import org.mario.components.Component;

import org.joml.Vector2f;

public class Box2DCollider extends Collider {
  private Vector2f halfSize = new Vector2f(1);
  private Vector2f origin   = new Vector2f();

  @Override
  public void editorUpdate(float dt) {
    Vector2f center = new Vector2f(this.gameObject.transform.position)
                            .add(this.offset);
    DebugDraw.addBox2D(
      center,
      this.halfSize,
      this.gameObject.transform.rotation
    );
  }

  public Vector2f getHalfSize()           { return halfSize; }
  public Vector2f getOrigin()             { return origin;   }
  public void     setHalfSize(Vector2f h) { halfSize = h;    }
}
