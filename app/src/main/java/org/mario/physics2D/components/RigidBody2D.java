package org.mario.physics2D.components;

import org.mario.components.Component;
import org.mario.jbox2d.dynamics.Body;
import org.mario.physics2D.enums.BodyType;

import org.joml.Vector2f;


public class RigidBody2D extends Component {

  private transient Body     rawBody;
  private           BodyType bodyType            = BodyType.Dynamic;
  private           Vector2f velocity            = new Vector2f();
  private           float    angularDamping      = 0.8f;
  private           float    linearDamping       = 0.9f;
  private           float    mass;
  private           boolean  fixedRotation       = false;
  private           boolean  continuousCollision = true;

  @Override
  public void update(float dt) {
    if (rawBody != null) {
      this.gameObject.transform.position.set(
        rawBody.getPosition().x,
        rawBody.getPosition().y
      );
      this.gameObject.transform.rotation = (float)Math.toDegrees(rawBody.getAngle());
    }
  }

  public Body     getRawBody()            { return rawBody;             }
  public BodyType getBodyType()           { return bodyType;            }
  public Vector2f getVelocity()           { return velocity;            }
  public float    getAngularDamping()     { return angularDamping;      }
  public float    getLinearDamping()      { return linearDamping;       }
  public float    getMass()               { return mass;                }
  public boolean  isFixedRotation()       { return fixedRotation;       }
  public boolean  isContinuousCollision() { return continuousCollision; }

  public void  setRawBody(Body b)                 { rawBody             =  b; }
  public void  setBodyType(BodyType bt)           { bodyType            = bt; }
  public void  setVelocity(Vector2f v)            { velocity            =  v; }
  public void  setAngularDamping(float ad)        { angularDamping      = ad; }
  public void  setlinearDamping(float ld)         { linearDamping       = ld; }
  public void  setMass(float m)                   { mass                =  m; }
  public void  setFixedRotation(boolean fr)       { fixedRotation       = fr; }
  public void  setContinuousCollision(boolean cc) { continuousCollision = cc; }
}
