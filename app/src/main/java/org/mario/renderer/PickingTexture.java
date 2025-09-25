package org.mario.renderer;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import static org.lwjgl.opengl.GL11.GL_RGB;
import static org.lwjgl.opengl.GL11.GL_NONE;
import static org.lwjgl.opengl.GL11.GL_FLOAT;
import static org.lwjgl.opengl.GL11.GL_REPEAT;
import static org.lwjgl.opengl.GL30.GL_RGB32F;
import static org.lwjgl.opengl.GL11.GL_NEAREST;
import static org.lwjgl.opengl.GL11.GL_TEXTURE;
import static org.lwjgl.opengl.GL30.GL_TEXTURE_2D;
import static org.lwjgl.opengl.GL30.GL_FRAMEBUFFER;
import static org.lwjgl.opengl.GL30.GL_RENDERBUFFER;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_S;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_T;
import static org.lwjgl.opengl.GL30.GL_DEPTH_ATTACHMENT;
import static org.lwjgl.opengl.GL30.GL_DEPTH_COMPONENT;
import static org.lwjgl.opengl.GL30.GL_READ_FRAMEBUFFER;
import static org.lwjgl.opengl.GL30.GL_DEPTH_COMPONENT32;
import static org.lwjgl.opengl.GL30.GL_COLOR_ATTACHMENT0;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER;
import static org.lwjgl.opengl.GL30.GL_FRAMEBUFFER_COMPLETE;

import org.mario.renderer.Texture;

public class PickingTexture {

  private int pickingTextureId, fbo, depthTexture;

  public PickingTexture(int width, int height) {
    if (!init(width, height)) assert false : "ERROR: initializing picking texture";
  }

  public boolean init(int width, int height) {
      fbo = GL30.glGenFramebuffers();
      GL30.glBindFramebuffer(GL_FRAMEBUFFER,  fbo);
      pickingTextureId = GL11.glGenTextures();
      GL11.glBindTexture(GL_TEXTURE_2D, pickingTextureId);
      GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
      GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);
      GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
      GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
      GL11.glTexImage2D(GL_TEXTURE_2D, 0, GL_RGB32F, width, height, 0, GL_RGB, GL_FLOAT, 0);
      GL30.glFramebufferTexture2D(
        GL_FRAMEBUFFER      ,
        GL_COLOR_ATTACHMENT0,
        GL_TEXTURE_2D       ,
        this.pickingTextureId,
        0
      );

      GL11.glEnable(GL_TEXTURE_2D);
      depthTexture = GL11.glGenTextures();
      GL11.glBindTexture(GL_TEXTURE_2D, depthTexture);
      GL11.glTexImage2D(GL_TEXTURE_2D, 0, GL_DEPTH_COMPONENT, width, height, 0, GL_DEPTH_COMPONENT, GL_FLOAT, 0);
      GL30.glFramebufferTexture2D(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_TEXTURE_2D, depthTexture, 0);

      GL11.glReadBuffer(GL_NONE);
      GL11.glDrawBuffer(GL_COLOR_ATTACHMENT0);

      if (GL30.glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
        assert false : "ERROR: Framebuffer is not complete";
        return false;
      }
      

      GL11.glBindTexture(GL_TEXTURE_2D, 0);
      GL30.glBindFramebuffer(GL_FRAMEBUFFER, 0);
    return true;
  }

  public void enableWriting() {
    GL30.glBindFramebuffer(GL_FRAMEBUFFER,  fbo);
  }

  public void disableWriting() {
    GL30.glBindFramebuffer(GL_FRAMEBUFFER,  0);
  }

  public int readPixel(int x, int y) {
    GL30.glBindFramebuffer(GL_READ_FRAMEBUFFER,  fbo);
    GL11.glReadBuffer(GL_COLOR_ATTACHMENT0);

    float[] pixels = new float[3];
    GL11.glReadPixels(x, y, 1, 1, GL_RGB, GL_FLOAT, pixels);
    return (int)(pixels[0]) - 1;
  }
}
