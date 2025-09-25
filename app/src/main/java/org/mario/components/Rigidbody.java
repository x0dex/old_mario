package org.mario.components;

import imgui.ImGui;

import org.joml.Vector3f;
import org.joml.Vector4f;

public class Rigidbody extends Component {

  private          Vector3f velocity     = new Vector3f(0,0.5f,0);
  private          int      colliderType = 0;
  public transient Vector4f tmp          = new Vector4f(0,0,0,0);
  public           boolean  isDynamic    = true;
  public           float    friction     = 0.8f;

  @Override
  public void update(float dt) {}
}
