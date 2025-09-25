package org.mario.renderer;

import java.nio.IntBuffer;
import java.nio.ByteBuffer;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.stb.STBImage;
import static org.lwjgl.opengl.GL11.GL_RGB;
import static org.lwjgl.opengl.GL11.GL_RGBA;
import static org.lwjgl.opengl.GL11.GL_REPEAT;
import static org.lwjgl.opengl.GL11.GL_LINEAR;
import static org.lwjgl.opengl.GL11.GL_NEAREST;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_2D;
import static org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_S;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_T;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER;

public class Texture {
  
  private           String filePath;
  private           int    width,height;
  private transient int    texID;
  
  public Texture() {
    this.width  = -1;
    this.height = -1;
    this.texID  = -1;
  }
  
  public Texture(int width, int height) {
    this.filePath = "Generated";

    texID = GL11.glGenTextures();
    GL11.glBindTexture(GL_TEXTURE_2D, texID);

    GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);

    GL11.glTexImage2D(
      GL_TEXTURE_2D, 0               , GL_RGBA ,
      width        , height          , 0       , 
      GL_RGBA      , GL_UNSIGNED_BYTE, 0
    );
 }

  public void init(String filepath) {
    this.filePath = filepath;

    texID = GL11.glGenTextures();
    GL11.glBindTexture(GL_TEXTURE_2D, texID);

    GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT); 
    GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);

    GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
    GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);

    IntBuffer  width    = BufferUtils.createIntBuffer(1);
    IntBuffer  height   = BufferUtils.createIntBuffer(1);
    IntBuffer  channels = BufferUtils.createIntBuffer(1);
    STBImage.stbi_set_flip_vertically_on_load(true);
    ByteBuffer image    = STBImage.stbi_load(filePath, width, height, channels, 0);

    if (image != null) {
      this.width  = width.get(0);
      this.height = height.get(0);
      int rgb = -1;
      int opa = channels.get(0);
      if      (opa == 3) rgb = GL_RGB;
      else if (opa == 4) rgb = GL_RGBA;
      else    assert false : "ERROR: opacity value error '" + channels.get(0) + "'";
      
      GL11.glTexImage2D(
        GL_TEXTURE_2D, 0               , rgb    ,
        width.get(0) , height.get(0)   , 0      , 
        rgb          , GL_UNSIGNED_BYTE, image
      );
    }
    else assert false : "ERROR: texture could not load image '" + filePath + "'";

    STBImage.stbi_image_free(image);
  }

  @Override
  public boolean equals(Object o) {
    if (o == null) return false;
    if (!(o instanceof Texture)) return false;
    Texture oTex = (Texture)o;
    return oTex.getWidth()  == this.width  && 
           oTex.getHeight() == this.height &&
           oTex.getId()     == this.texID  &&
           oTex.getFilepath().equals(this.filePath);
  }

  public String getFilepath() { return this.filePath;                     }
  public void   bind()        { GL11.glBindTexture(GL_TEXTURE_2D, texID); }
  public void   unbind()      { GL11.glBindTexture(GL_TEXTURE_2D,     0); }
  public int    getWidth()    { return this.width;                        }
  public int    getHeight()   { return this.height;                       }
  public int    getId()       { return texID;                             }
} 
