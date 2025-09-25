package org.mario.jade;

import org.lwjgl.Version;
import org.lwjgl.opengl.GL;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;
import org.lwjgl.glfw.Callbacks;
import org.lwjgl.glfw.GLFWErrorCallback;
import static org.lwjgl.opengl.GL11.GL_ONE;
import static org.lwjgl.opengl.GL11.GL_BLEND;
import static org.lwjgl.system.MemoryUtil.NULL;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE;
import static org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT;
import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT;
import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_RIGHT;
import static org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA;

import org.mario.scenes.Scene;
import org.mario.util.AssetPool;
import org.mario.renderer.Shader;
import org.mario.renderer.Renderer;
import org.mario.renderer.DebugDraw;
import org.mario.observers.Observer;
import org.mario.renderer.FrameBuffer;
import org.mario.observers.EventSystem;
import org.mario.observers.events.Event;
import org.mario.scenes.SceneInitializer;
import org.mario.renderer.PickingTexture;
import org.mario.observers.events.EventType;
import org.mario.scenes.LevelEditorSceneInitializer;

public class Window implements Observer {
  private static Window  window;
  private String         title;
  private long           glfwWindow;
  private ImGuiLayer     imguiLayer;
  private int            width,height;
  private FrameBuffer    frameBuffer;
  private PickingTexture pickingTexture;
  private boolean        runtimePlaying;

  private static Scene currentScene;

  private Window() {
    this.width  = 1920;
    this.height = 1080;
    this.title  = "Mario";
    EventSystem.addObserver(this);
  }

  public static void changeScene(SceneInitializer sceneInitializer) {
    if (currentScene != null) currentScene.destroy();

    getImguiLayer().getPropertiesWindow().setActiveGameObject(null);
    currentScene = new Scene(sceneInitializer);
    currentScene.load();
    currentScene.init();
    currentScene.start();
  }

  public static Window get() {
    if (Window.window == null) Window.window = new Window();
    return Window.window;
  }

  public static Scene getScene() { return get().currentScene; }

  public void init() {
    GLFWErrorCallback.createPrint(System.err).set();
    if (!GLFW.glfwInit())
      throw new IllegalStateException("Unable to initialize GLFW.");

    GLFW.glfwDefaultWindowHints();
    GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,  GLFW.GLFW_FALSE);
    GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, GLFW.GLFW_TRUE);
    GLFW.glfwWindowHint(GLFW.GLFW_MAXIMIZED, GLFW.GLFW_TRUE);

    glfwWindow = GLFW.glfwCreateWindow(this.width, this.height, this.title, NULL, NULL);
    if (glfwWindow == NULL)
      throw new IllegalStateException("failed to create the GLFW window.");

    GLFW.glfwSetCursorPosCallback(glfwWindow,      MouseListener::mousePosCallback);
    GLFW.glfwSetMouseButtonCallback(glfwWindow, MouseListener::mouseButtonCallback);
    GLFW.glfwSetScrollCallback(glfwWindow,      MouseListener::mouseScrollCallback);
    GLFW.glfwSetKeyCallback(glfwWindow,                   KeyListener::keyCallback);
    GLFW.glfwSetWindowSizeCallback(glfwWindow, (w, newWidth, newHeight) -> {
      Window.setWidth(newWidth);
      Window.setHeight(newHeight);
    });

    GLFW.glfwMakeContextCurrent(glfwWindow);
    GLFW.glfwSwapInterval(1);
    GLFW.glfwShowWindow(glfwWindow);
    GL.createCapabilities();
    GL11.glEnable(GL_BLEND);
    GL11.glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);

    this.frameBuffer = new FrameBuffer(1920,1080);
    this.pickingTexture = new PickingTexture(1920, 1080);
    GL11.glViewport(0,0,1920,1080);
    this.imguiLayer = new ImGuiLayer(glfwWindow, pickingTexture);
    this.imguiLayer.initImGui();

    Window.changeScene(new LevelEditorSceneInitializer());
  }

  public void loop() {
    float beginTime = (float)GLFW.glfwGetTime();
    float endTime   =  0f;
    float dt        = -1f;

    Shader defaultShader = AssetPool.getShader("assets/shaders/default.glsl");
    Shader pickingShader = AssetPool.getShader("assets/shaders/pickingShader.glsl");


    while (!GLFW.glfwWindowShouldClose(glfwWindow)) {
      GLFW.glfwPollEvents();
      GL11.glDisable(GL_BLEND);
      pickingTexture.enableWriting();
      GL11.glViewport(0,0,1920,1080);
      GL11.glClearColor(0,0,0,0);
      GL11.glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
      Renderer.bindShader(pickingShader); 
      currentScene.render();

      pickingTexture.disableWriting();
      GL11.glEnable(GL_BLEND);

      DebugDraw.beginFrame();
      this.frameBuffer.bind();
      GL11.glClearColor(1,1,1,1);
      GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);


      if (0 <= dt) {
        DebugDraw.draw();
        Renderer.bindShader(defaultShader);
        if   (runtimePlaying) currentScene.update(dt);
        else                  currentScene.editorUpdate(dt);
        currentScene.render();
      }
      this.frameBuffer.unbind();

      this.imguiLayer.update(dt, currentScene);

      GLFW.glfwSwapBuffers(glfwWindow);
      MouseListener.endFrame();

      endTime   = (float)GLFW.glfwGetTime(); 
      dt        = endTime - beginTime;
      beginTime = endTime;

    }
  }

  public void run() {
    System.out.println("Hello LWJGL " + Version.getVersion() + "!");
    init();
    loop();
    Callbacks.glfwFreeCallbacks(glfwWindow);
    GLFW.glfwDestroyWindow(glfwWindow);
    GLFW.glfwTerminate();
    GLFW.glfwSetErrorCallback(null).free();
  }

  @Override
  public void onNotify(GameObject object, Event event) {
    switch (event.type) {
      case GameEngineStartPlay:
        this.runtimePlaying = true;
        currentScene.save();
        Window.changeScene(new LevelEditorSceneInitializer());
        break;
      case GameEngineStopPlay:
        this.runtimePlaying = false;
        Window.changeScene(new LevelEditorSceneInitializer());
        break;
      case LoadLevel:
        Window.changeScene(new LevelEditorSceneInitializer());
        break;
      case SaveLevel:
        currentScene.save();
        break;
      
    }
  }

  public static ImGuiLayer getImguiLayer()     { return get().imguiLayer;  }
  public static float getTargetAspectRatio()   { return 16f / 9f;          }
  public static FrameBuffer getFramebuffer()   { return get().frameBuffer; }
  public static int   getWidth()               { return get().width;       }
  public static int   getHeight()              { return get().height;      }
  public static void  setWidth(int newWidth)   { get().width  = newWidth;  }
  public static void  setHeight(int newHeight) { get().height = newHeight; }
}
