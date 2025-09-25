package org.mario.components;

import org.mario.renderer.Texture;

import org.joml.Vector2f;

public class Sprite {

  private Texture    texture;
  private float      width, height;
  private Vector2f[] texCoords = {
      new Vector2f(1,1),
      new Vector2f(1,0),
      new Vector2f(0,0),
      new Vector2f(0,1)
    };
 
  public int        getTexId() {
    return (texture == null) ? -1 : texture.getId();
  }
  public float      getWidth()              { return this.width;     }
  public float      getHeight()             { return this.height;    }
  public Texture    getTexture()            { return this.texture;   }
  public Vector2f[] getTexCoords()          { return this.texCoords; }
  public void       setTexture(Texture tex) { this.texture = tex;    }
  public void       setWidth(float width)   { this.width  = width;   }
  public void       setHeight(float height) { this.height = height;  }
  public void       setTexCoords(Vector2f[] texCoords) {
    this.texCoords = texCoords;
  }
}
