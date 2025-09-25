package org.mario.scenes;

import imgui.ImGui;

import org.joml.Vector2f;

import java.util.List;
import java.util.Optional;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.mario.jade.Camera;
import org.mario.jade.Transform;
import org.mario.jade.GameObject;
import org.mario.renderer.Renderer;
import org.mario.physics2D.Physics2D;
import org.mario.components.Component;
import org.mario.jade.GameObjectDeserializer;
import org.mario.components.ComponentDeserializer;


public class Scene {

  private SceneInitializer sceneInitializer;
  private Renderer         renderer;
  private List<GameObject> gameObjects;
  private boolean          isRunning;
  private Camera           camera;
  private Physics2D        physics2D;
  
  public Scene(SceneInitializer sceneInitializer) {
    this.sceneInitializer = sceneInitializer;
    this.physics2D        = new Physics2D();
    this.renderer         = new Renderer();
    this.gameObjects      = new ArrayList<>();
    this.isRunning        = false;
  }

  public void init() {
    this.camera = new Camera(new Vector2f(0, 0));
    this.sceneInitializer.loadResources(this);
    this.sceneInitializer.init(this);
  }

  public void update(float dt) {
    this.camera.adjustProjection(); 
    this.physics2D.update(dt);
    for (int i = 0; i < gameObjects.size(); ++i) {
      GameObject go = gameObjects.get(i);
      go.update(dt);
      if (go.isDead()) { 
        gameObjects.remove(i);
        this.renderer.destroyGameObject(go);
        this.physics2D.destroyGameObject(go);
        i--;
      }
    }
  }

  public void editorUpdate(float dt) {
    this.camera.adjustProjection();
    for (int i = 0; i < gameObjects.size(); ++i) {
      GameObject go = gameObjects.get(i);
      go.editorUpdate(dt);
      if (go.isDead()) { 
        gameObjects.remove(i);
        this.renderer.destroyGameObject(go);
        this.physics2D.destroyGameObject(go);
        i--;
      }
    }
  }
  
  public void start() {
    for (int i = 0; i < gameObjects.size(); ++i) {
      GameObject go = gameObjects.get(i);
      go.start();
      this.renderer.add(go);
      this.physics2D.add(go);
    }
    isRunning = true;
  }
  
  public void addGameObjectToScene(GameObject go) {
    gameObjects.add(go);
    if (isRunning) {
      go.start(); 
      this.renderer.add(go);
      this.physics2D.add(go);
    }
  } 


  public GameObject getGameObject(int gameObjectId) {
    Optional<GameObject> result = this.gameObjects.stream()
                                                  .filter(gameObject -> gameObject.getUid() == gameObjectId)
                                                  .findFirst();
    return result.orElse(null);
  }

  public GameObject createGameObject(String name) {
    GameObject go = new GameObject(name);
    go.addComponent(new Transform());
    go.transform = go.getComponent(Transform.class);
    return go;
  }

  public void load() {
    Gson gson = new GsonBuilder().setPrettyPrinting()
                                 .registerTypeAdapter(Component.class, new ComponentDeserializer())
                                 .registerTypeAdapter(GameObject.class, new GameObjectDeserializer())
                                 .create();
    String inFile = "";
    try { inFile = new String(Files.readAllBytes(Paths.get("level.txt"))); }
    catch(IOException e) { e.printStackTrace(); }

    if (!inFile.equals("") && !inFile.equals("[]")) {
      int maxGoId = -1;
      int maxCompId = -1;
      GameObject[] objs = gson.fromJson(inFile, GameObject[].class);
      for (int i = 0; i < objs.length; ++i) {
        addGameObjectToScene(objs[i]);
        for (Component c : objs[i].getAllComponents()) {
          if (c.getUid() > maxCompId) maxCompId = c.getUid();
        }
        if (objs[i].getUid() > maxGoId) maxGoId = objs[i].getUid();
      }

      ++maxGoId;
      ++maxCompId;
      GameObject.init(maxGoId);
      Component.init(maxCompId);
    }
  }

  public void save() {
    Gson gson = new GsonBuilder().setPrettyPrinting()
                                 .registerTypeAdapter(Component.class, new ComponentDeserializer())
                                 .registerTypeAdapter(GameObject.class, new GameObjectDeserializer())
                                 .create();
    try {
      FileWriter writer = new FileWriter("level.txt");
      List<GameObject> objsToSerialize = new ArrayList<>();
      for (GameObject obj : this.gameObjects) {
        if (obj.doSerialization()) {
          objsToSerialize.add(obj);
        }
      }
      writer.write(gson.toJson(objsToSerialize));
      writer.close();
    }
    catch (IOException e) { e.printStackTrace(); }
  }

  public void destroy() {
    for (GameObject go : gameObjects)
      go.destroy();
  }

  public void render()                     { this.renderer.render();         }
  public void imgui()                      { this.sceneInitializer.imgui();  }
  public Camera camera()                   { return this.camera;             }
  public List<GameObject> getGameObjects() { return this.gameObjects;        }
}
