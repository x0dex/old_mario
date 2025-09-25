package org.mario.physics2D;

import org.mario.jade.Transform;
import org.mario.jade.GameObject;
import org.mario.jbox2d.common.Vec2;
import org.mario.jbox2d.dynamics.Body;
import org.mario.jbox2d.dynamics.World;
import org.mario.physics2D.components.*;
import org.mario.jbox2d.dynamics.BodyDef;
import org.mario.jbox2d.dynamics.BodyType;
import org.mario.jbox2d.collision.shapes.PolygonShape;

import org.joml.Vector2f;

public class Physics2D {

  private Vec2  gravity            = new Vec2(0, -10f);
  private World world              = new World(gravity);
  private float physicsTime        = 0f;
  private float physicsTimeStep    = 1 / 60f;
  private int   velocityIterations = 8;
  private int   positionIterations = 3;

  public void add(GameObject go) {
    RigidBody2D rb = go.getComponent(RigidBody2D.class);
    if (rb != null && rb.getRawBody() == null) {
      Transform transform = go.transform;

      BodyDef bodyDef        = new BodyDef();
      bodyDef.angle          = (float)Math.toRadians(transform.rotation);
      bodyDef.position.set(transform.position.x, transform.position.y);
      bodyDef.angularDamping = rb.getAngularDamping();
      bodyDef.linearDamping  = rb.getLinearDamping();
      bodyDef.fixedRotation  = rb.isFixedRotation();
      bodyDef.bullet         = rb.isContinuousCollision();

      switch (rb.getBodyType()) {
        case Kinematic:
          bodyDef.type = org.mario.jbox2d.dynamics.BodyType.KINEMATIC; break;
        case Static:
          bodyDef.type = org.mario.jbox2d.dynamics.BodyType.STATIC;    break;
        case Dynamic:
          bodyDef.type = org.mario.jbox2d.dynamics.BodyType.DYNAMIC;   break;
      }

      PolygonShape shape = new PolygonShape();
      CircleCollider circleCollider;
      Box2DCollider  boxCollider;

      if       ((circleCollider = go.getComponent(CircleCollider.class)) != null) {
        shape.setRadius(circleCollider.getRadius());
      }
      else if ((boxCollider     = go.getComponent(Box2DCollider.class)) != null)  {
        Vector2f halfSize = new Vector2f(boxCollider.getHalfSize()).mul(0.5f);
        Vector2f offSet   = boxCollider.getOffset();
        Vector2f origin   = new Vector2f(boxCollider.getOrigin());
        shape.setAsBox(
          halfSize.x,
          halfSize.y,
          new Vec2(origin.x, origin.y),
          0
        );
        Vec2 pos = bodyDef.position;
        float xPos = pos.x + offSet.x;
        float yPos = pos.y + offSet.y;
        bodyDef.position.set(xPos, yPos);
      }

      Body body = this.world.createBody(bodyDef);
      rb.setRawBody(body);
      body.createFixture(shape, rb.getMass());
    }  
  }

  public void destroyGameObject(GameObject go) {
    RigidBody2D rb = go.getComponent(RigidBody2D.class);
    if (rb != null) {
      if (rb.getRawBody() != null) {
        world.destroyBody(rb.getRawBody());
        rb.setRawBody(null);
      }
    }
  }

  public float update(float dt) {
    physicsTime += dt;
    if (physicsTime >= 0f) {
      physicsTime -= physicsTimeStep;
      world.step(physicsTime, velocityIterations, positionIterations);
    }
    return 0f;
  }
}
