package org.mario.components;

import org.joml.Vector2f;
import org.joml.Vector4f;

import org.mario.jade.Window;
import org.mario.jade.Prefabs;
import org.mario.jade.GameObject;
import org.mario.jade.KeyListener;
import org.mario.jade.MouseListener;
import org.mario.editor.PropertiesWindow;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_D;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_DELETE;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_CONTROL;
import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT;

public class Gizmo extends Component {
  
  private   Vector4f         xAxisColor      = new Vector4f(1,0.3f,0.3f,1);
  private   Vector4f         yAxisColor      = new Vector4f(0.3f,1,0.3f,1);
  private   Vector4f         xAxisColorHover = new Vector4f(1,0,0,1);
  private   Vector4f         yAxisColorHover = new Vector4f(0,1,0,1);
  private   Vector2f         xAxisOffset     = new Vector2f(24 / 80f,-6 / 80f);
  private   Vector2f         yAxisOffset     = new Vector2f(-7 / 80f,21 / 80f);
  private   GameObject       xAxisObject;
  private   GameObject       yAxisObject;
  protected GameObject       activeGameObject;
  private   SpriteRenderer   xAxisSprite;
  private   SpriteRenderer   yAxisSprite;
  private   PropertiesWindow propertiesWindow;
  private   float            gizmoWidth      = 16 / 80f;
  private   float            gizmoHeight     = 48 / 80f;
  protected boolean          xAxisActive     = false;
  protected boolean          yAxisActive     = false;
  private   boolean          using           = false;
  

  public Gizmo(Sprite arrowSprite, PropertiesWindow propertiesWindow) {
    this.xAxisObject = Prefabs.generateSpriteObject(arrowSprite, gizmoWidth, gizmoHeight);
    this.yAxisObject = Prefabs.generateSpriteObject(arrowSprite, gizmoWidth, gizmoHeight);
    this.xAxisSprite = this.xAxisObject.getComponent(SpriteRenderer.class);
    this.yAxisSprite = this.yAxisObject.getComponent(SpriteRenderer.class);
    this.propertiesWindow = propertiesWindow;

    this.xAxisObject.addComponent(new NonPickable());
    this.yAxisObject.addComponent(new NonPickable());

    Window.getScene().addGameObjectToScene(this.xAxisObject);
    Window.getScene().addGameObjectToScene(this.yAxisObject);
  } 
  
  @Override
  public void start() {
    this.xAxisObject.transform.rotation =  90;
    this.yAxisObject.transform.rotation = 180;
    this.xAxisObject.transform.zIndex   = 100;
    this.yAxisObject.transform.zIndex   = 100;
    this.xAxisObject.setNoSerialize();
    this.yAxisObject.setNoSerialize();
  }

  @Override
  public void update(float dt) {
    if (using) this.setInactive();
  }

  @Override
  public void editorUpdate(float dt) {
    if (!using) return;

    this.activeGameObject = this.propertiesWindow.getActiveGameObject();
    if   (this.activeGameObject != null) {
      this.setActive();
      if (
        KeyListener.isKeyPressed(GLFW_KEY_LEFT_CONTROL) &&
        KeyListener.keyBeginPress(GLFW_KEY_D)
      ) {
        GameObject newObj = this.activeGameObject.copy();
        Window.getScene().addGameObjectToScene(newObj);
        newObj.transform.position.add(0.1f, 0.1f);
        this.propertiesWindow.setActiveGameObject(newObj);
        return;
      }
      else if (KeyListener.keyBeginPress(GLFW_KEY_DELETE)) {
        activeGameObject.destroy();
        this.setInactive();
        this.propertiesWindow.setActiveGameObject(null);
        return;
      }
    }
    else { this.setInactive(); return; }

    boolean xAxisHot = checkXHoverState();
    boolean yAxisHot = checkYHoverState();

    if (
      (xAxisHot || xAxisActive)  &&
      MouseListener.isDragging() &&
      MouseListener.mouseButtonDown(GLFW_MOUSE_BUTTON_LEFT)
    ) {
      xAxisActive =  true;
      yAxisActive = false;
    }
    else if (
      (yAxisHot || yAxisActive)  &&
      MouseListener.isDragging() &&
      MouseListener.mouseButtonDown(GLFW_MOUSE_BUTTON_LEFT)
    ) {
      xAxisActive = false;
      yAxisActive =  true;
    }
    else {
      xAxisActive = false;
      yAxisActive = false;
    }
    
    if (this.activeGameObject != null) {
      this.xAxisObject.transform.position.set(this.activeGameObject.transform.position);
      this.yAxisObject.transform.position.set(this.activeGameObject.transform.position);
      this.xAxisObject.transform.position.add(this.xAxisOffset);
      this.yAxisObject.transform.position.add(this.yAxisOffset);
    }
  }

  private void setActive() {
    this.xAxisSprite.setColor(xAxisColor);
    this.yAxisSprite.setColor(yAxisColor);
  }

  private void setInactive() {
    this.activeGameObject = null;
    this.xAxisSprite.setColor(new Vector4f(0,0,0,0));
    this.yAxisSprite.setColor(new Vector4f(0,0,0,0));
  }

  private boolean checkXHoverState() {
    Vector2f mousePos = MouseListener.getWorld(); 
    if (
      mousePos.x <= xAxisObject.transform.position.x + (gizmoHeight / 2f) &&
      mousePos.x >= xAxisObject.transform.position.x - (gizmoWidth  / 2f) &&
      mousePos.y >= xAxisObject.transform.position.y - (gizmoHeight / 2f) &&
      mousePos.y <= xAxisObject.transform.position.y + (gizmoWidth  / 2f)
    ) {
      xAxisSprite.setColor(xAxisColorHover);
      return true;
    }
    xAxisSprite.setColor(xAxisColor);
    return false;
  }

  private boolean checkYHoverState() {
    Vector2f mousePos = MouseListener.getWorld(); 
    if (
      mousePos.x <= yAxisObject.transform.position.x + (gizmoWidth  / 2f) &&
      mousePos.x >= yAxisObject.transform.position.x - (gizmoWidth  / 2f) &&
      mousePos.y <= yAxisObject.transform.position.y + (gizmoHeight / 2f) &&
      mousePos.y >= yAxisObject.transform.position.y - (gizmoHeight / 2f) 
    ) {
      yAxisSprite.setColor(yAxisColorHover);
      return true;
    }
    yAxisSprite.setColor(yAxisColor);
    return false;
  }
  
  public void setNotUsing () {
    this.using = false;
    this.setInactive();
  }

  public void setUsing    () { this.using = true; }
}
