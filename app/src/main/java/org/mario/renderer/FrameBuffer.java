package org.mario.renderer;

import org.lwjgl.opengl.GL30;
import static org.lwjgl.opengl.GL30.GL_TEXTURE_2D;
import static org.lwjgl.opengl.GL30.GL_FRAMEBUFFER;
import static org.lwjgl.opengl.GL30.GL_RENDERBUFFER;
import static org.lwjgl.opengl.GL30.GL_DEPTH_ATTACHMENT;
import static org.lwjgl.opengl.GL30.GL_DEPTH_COMPONENT32;
import static org.lwjgl.opengl.GL30.GL_COLOR_ATTACHMENT0;
import static org.lwjgl.opengl.GL30.GL_FRAMEBUFFER_COMPLETE;

import org.mario.renderer.Texture;

public class FrameBuffer {

  private int fboID;
  private Texture texture;

  public FrameBuffer(int width, int height) {

      fboID = GL30.glGenFramebuffers();
      GL30.glBindFramebuffer(GL_FRAMEBUFFER,  fboID);
      this.texture = new Texture(width, height);
      GL30.glFramebufferTexture2D(
        GL_FRAMEBUFFER      ,
        GL_COLOR_ATTACHMENT0,
        GL_TEXTURE_2D       ,
        this.texture.getId(),
        0
      );
      int rboID = GL30.glGenRenderbuffers();
      GL30.glBindRenderbuffer(GL_RENDERBUFFER,  rboID);
      GL30.glRenderbufferStorage(
        GL_RENDERBUFFER     ,
        GL_DEPTH_COMPONENT32,
        width               ,
        height
      );
      GL30.glFramebufferRenderbuffer(
        GL_FRAMEBUFFER     ,
        GL_DEPTH_ATTACHMENT,
        GL_RENDERBUFFER    ,
        rboID
      );

      if (GL30.glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE)
        assert false : "ERROR: Framebuffer is not complete";

      GL30.glBindFramebuffer(GL_FRAMEBUFFER, 0);
  }

  public void bind()         { GL30.glBindFramebuffer(GL_FRAMEBUFFER,  fboID); }
  public void unbind()       { GL30.glBindFramebuffer(GL_FRAMEBUFFER, 0);      }
  public int  getFboID()     { return this.fboID;                              }
  public int  getTextureId() { return this.texture.getId();                    }
}
