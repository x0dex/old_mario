package org.mario.components;

import imgui.ImGui;

import org.mario.editor.JImGui;
import org.mario.jade.Transform;
import org.mario.renderer.Texture;

import org.joml.Vector4f;
import org.joml.Vector2f;

public class SpriteRenderer extends Component {

  private           Vector4f  color         = new Vector4f(1,1,1,1);
  private           Sprite    sprite        = new Sprite();
  private transient boolean   isDirty       = true;
  private transient Transform lastTransform;

  @Override
  public void start() {
    this.lastTransform = gameObject.transform.copy();
  }

  @Override
  public void update(float dt) {
    if (!this.lastTransform.equals(this.gameObject.transform)) {
      this.gameObject.transform.copy(this.lastTransform);
      isDirty = true;
    }
  }

  @Override
  public void editorUpdate(float dt) {
    if (!this.lastTransform.equals(this.gameObject.transform)) {
      this.gameObject.transform.copy(this.lastTransform);
      isDirty = true;
    }
  }

  public void setColor(Vector4f color) {
    if (!this.color.equals(color)) {
      this.isDirty = true;
      this.color.set(color);
    }
  }

  @Override
  public void imgui() {
    if (JImGui.colorPicker4("Color Picker", this.color))
      this.isDirty = true;
  }

  public void setDirty() {
    this.isDirty = true;
  }
  
  public void setTexture(Texture texture) { this.sprite.setTexture(texture);           }
  public boolean    isDirty()             { return this.isDirty;                       }
  public void       setClean()            { this.isDirty = false;                      }
  public Vector4f   getColor()            { return this.color;                         }
  public Texture    getTexture()          { return sprite.getTexture();                }
  public Vector2f[] getTexCoords()        { return sprite.getTexCoords();              }
  public void setSprite(Sprite sprite)    { this.sprite = sprite; this.isDirty = true; }
}
