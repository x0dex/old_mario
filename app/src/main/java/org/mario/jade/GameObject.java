package org.mario.jade;

import java.util.List;
import java.util.ArrayList;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.mario.util.AssetPool;
import org.mario.components.Component;
import org.mario.components.SpriteRenderer;
import org.mario.components.ComponentDeserializer;

import imgui.ImGui;

public class GameObject {

  private static int ID_COUNTER =  0;
  private int uid               = -1;
  private List<Component> components;
  public  String name;
  private boolean doSerialization =  true;
  private boolean isDead          = false;
  public transient Transform transform;
  
  public GameObject(String name) {
    this.name       = name;
    this.components = new ArrayList<>();
    this.uid        = ID_COUNTER++;
  }

  public GameObject copy() {
    Gson gson = new GsonBuilder()
                      .registerTypeAdapter(Component.class, new ComponentDeserializer())
                      .registerTypeAdapter(GameObject.class, new GameObjectDeserializer())
                      .create();
    String objAsJson = gson.toJson(this);
    GameObject obj = gson.fromJson(objAsJson, GameObject.class);
    obj.generateUid();
    for (Component c : obj.getAllComponents()) {
      c.generateId();
    }

    SpriteRenderer sprite = obj.getComponent(SpriteRenderer.class);
    if (sprite != null && sprite.getTexture() != null) {
      sprite.setTexture(AssetPool.getTexture(sprite.getTexture().getFilepath()));
    }
    return obj;
  }


  public <T extends Component> T getComponent(Class<T> componentClass) {
    for (Component c : components) {
      if (componentClass.isAssignableFrom(c.getClass())) {
        try   { return componentClass.cast(c); }
        catch (ClassCastException e) {
          e.printStackTrace();
          assert false : "ERROR: Casting component.";
        }
      }
    }
    return null;
  }

  public <T extends Component> void removeComponent(Class<T> componentClass) {
    for (int i = 0; i < components.size(); ++i) {
      Component c = components.get(i);
      if (componentClass.isAssignableFrom(c.getClass())) {
        components.remove(i);
        return;
      }
    }
  }

  public void addComponent(Component c) {
    c.generateId();
    this.components.add(c);
    c.gameObject = this;
  }

  public void imgui() {
    for (Component c : components) {
      if (ImGui.collapsingHeader(c.getClass().getSimpleName()))
        c.imgui();
    }
  }

  public void setNoSerialize() {
    this.doSerialization = false;
  }

  public boolean doSerialization() {
    return this.doSerialization;
  }
  
  public void start() {
    for (int i = 0; i < components.size(); ++i)
      components.get(i).start();
  }
  
  public void update(float dt) {
    for (int i = 0; i < components.size(); ++i)
      components.get(i).update(dt);
  }
  
  public void editorUpdate(float dt) {
    for (int i = 0; i < components.size(); ++i)
      components.get(i).editorUpdate(dt);
  }

  public void destroy() {
    this.isDead = true;
    for (int i = 0; i < components.size(); ++i)
      components.get(i).destroy();
  }

  public void generateUid() {
    this.uid = ID_COUNTER++;
  }

  public boolean         isDead()           { return this.isDead;     }
  public List<Component> getAllComponents() { return this.components; }
  public int             getUid()           { return this.uid;        }
  public static void     init(int maxId)    { ID_COUNTER = maxId;     }
}
