package org.mario.renderer;

import java.util.List;
import java.util.Arrays;
import java.util.ArrayList;

import org.joml.Vector2f;
import org.joml.Vector3f;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import static org.lwjgl.opengl.GL11.GL_FLOAT;
import static org.lwjgl.opengl.GL11.GL_LINES;
import static org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.GL_DYNAMIC_DRAW;

import org.mario.util.JMath;
import org.mario.jade.Window;
import org.mario.util.AssetPool;


public class DebugDraw {
  private static int MAX_LINES = 500;
  private static List<Line2D> lines = new ArrayList<>();
  private static float[] vertexArray = new float[MAX_LINES * 6 * 2];

  private static Shader shader = AssetPool.getShader("assets/shaders/debugLine2D.glsl");

  private static int vaoID, vboID;

  private static boolean started;

  public static void start() {
      vaoID = GL30.glGenVertexArrays();
      GL30.glBindVertexArray(vaoID);

      vboID = GL15.glGenBuffers();
      GL15.glBindBuffer(GL_ARRAY_BUFFER, vboID);
      GL15.glBufferData(GL_ARRAY_BUFFER, vertexArray.length * Float.BYTES, GL_DYNAMIC_DRAW);

      GL20.glVertexAttribPointer(0, 3, GL_FLOAT, false, 6*Float.BYTES, 0);
      GL20.glEnableVertexAttribArray(0);

      GL20.glVertexAttribPointer(1, 3, GL_FLOAT, false, 6*Float.BYTES, 3*Float.BYTES);
      GL20.glEnableVertexAttribArray(1);

      GL11.glLineWidth(2.0f);      
  }

  public static void beginFrame() {
    if (!started) {
      start();
      started = true;
    }

    for (int i = 0; i < lines.size(); ++i) {
      if (lines.get(i).beginFrame() < 0) {
        lines.remove(i);
        i--;
      }
    }
  }

  public static void draw() {
    if (lines.size() <= 0) return;
    int index = 0;
    for (Line2D line : lines) {
      for (int i = 0; i < 2; ++i) {
        Vector2f position = (i == 0) ? line.getFrom() : line.getTo();
        Vector3f color = line.getColor(); 

        vertexArray[index  ] = position.x;
        vertexArray[index+1] = position.y;
        vertexArray[index+2] = -10.0f;
        
        vertexArray[index+3] = color.x;
        vertexArray[index+4] = color.y;
        vertexArray[index+5] = color.z;
        index += 6;
      }
    }
    GL15.glBindBuffer(GL_ARRAY_BUFFER, vboID);
    float[] fa = Arrays.copyOfRange(vertexArray, 0, lines.size()*6*2);
    GL15.glBufferSubData(GL_ARRAY_BUFFER, 0, fa);
    shader.use();
    shader.uploadMat4f("uProjection", Window.getScene().camera().getProjectionMatrix());
    shader.uploadMat4f("uView"      , Window.getScene().camera().getViewMatrix());

    GL30.glBindVertexArray(vaoID);
    GL20.glEnableVertexAttribArray(0);
    GL20.glEnableVertexAttribArray(1);

    GL11.glDrawArrays(GL_LINES, 0, lines.size()*6*2);

    GL20.glDisableVertexAttribArray(0);
    GL20.glDisableVertexAttribArray(1);
    GL30.glBindVertexArray(0);

    shader.detach();
  }
  
  public static void addLine2D(Vector2f from, Vector2f to) {
    addLine2D(from, to, new Vector3f(0,1,0),1);
  }
  
  public static void addLine2D(Vector2f from, Vector2f to, Vector3f color) {
    addLine2D(from, to, color, 1);
  }

  public static void addLine2D(Vector2f from, Vector2f to, Vector3f color, int lifetime) {
    if (lines.size() >= MAX_LINES) return;
    DebugDraw.lines.add(new Line2D(from, to, color, lifetime));
  }
  
  public static void addBox2D(Vector2f center, Vector2f dimensions, float rotation) {
    addBox2D(center, dimensions, rotation, new Vector3f(0,1,0),1);
  }
  
  public static void addBox2D(Vector2f center, Vector2f dimensions, float rotation, Vector3f color) {
    addBox2D(center, dimensions, rotation, color, 1);
  }
  
  public static void addBox2D(
    Vector2f center, Vector2f dimensions, float rotation, 
    Vector3f color , int      lifetime
  ) {
  
    Vector2f min = new Vector2f(center).sub(new Vector2f(dimensions).mul(.5f));
    Vector2f max = new Vector2f(center).add(new Vector2f(dimensions).mul(.5f));

    Vector2f[] vertices = {
      new Vector2f(min.x, min.y),
      new Vector2f(min.x, max.y),
      new Vector2f(max.x, max.y),
      new Vector2f(max.x, min.y)
    };

    if (rotation != 0)
      for (Vector2f vert : vertices)
        JMath.rotate(vert, rotation, center);

    addLine2D(vertices[0], vertices[1], color, lifetime);
    addLine2D(vertices[0], vertices[3], color, lifetime);
    addLine2D(vertices[1], vertices[2], color, lifetime);
    addLine2D(vertices[2], vertices[3], color, lifetime);
  }
  
  public static void addCircle(Vector2f center, float radius) {
    addCircle(center, radius, new Vector3f(0,1,0),1);
  }
  
  public static void addCircle(Vector2f center, float radius, Vector3f color) {
    addCircle(center, radius, color, 1);
  }

  public static void addCircle(Vector2f center, float radius, Vector3f color, int lifetime) {
    Vector2f[] points = new Vector2f[20];
    int increment = 360 / points.length;
    int currentAngle = 0;

    for (int i = 0; i < points.length; ++i) {
      Vector2f tmp = new Vector2f(0, radius);
      JMath.rotate(tmp, currentAngle, new Vector2f());
      points[i] = new Vector2f(tmp).add(center);

      if (i > 0) addLine2D(points[i-1], points[i], color, lifetime);

      currentAngle += increment;
    }

    addLine2D(points[points.length-1], points[0], color, lifetime);
  }
}
