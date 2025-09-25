package org.mario.editor;

import imgui.ImGui;
import imgui.ImVec2;
import imgui.flag.ImGuiWindowFlags;

import org.joml.Vector2f;

import org.mario.jade.Window;
import org.mario.jade.MouseListener;
import org.mario.observers.EventSystem;
import org.mario.observers.events.Event;
import org.mario.observers.events.EventType;

public class GameViewWindow {

  private float leftX, rightX, topY, bottomY;
  private boolean isPlaying;

  public void imgui() {
    ImGui.begin(
      "Game Viewport", 
      ImGuiWindowFlags.NoScrollbar       | 
      ImGuiWindowFlags.NoScrollWithMouse |
      ImGuiWindowFlags.MenuBar
    );

    ImGui.beginMenuBar();
    if (ImGui.menuItem("Play", "", isPlaying, !isPlaying)) {
      isPlaying = true;
      EventSystem.notify(null, new Event(EventType.GameEngineStartPlay));
    }
    if (ImGui.menuItem("Stop", "", !isPlaying, isPlaying)) {
      isPlaying = false;
      EventSystem.notify(null, new Event(EventType.GameEngineStopPlay));
    }
    ImGui.endMenuBar();

    ImGui.setCursorPos(ImGui.getCursorPosX(), ImGui.getCursorPosY());
    ImVec2 windowSize = getLargestSizeForViewport();
    ImVec2 windowPos  = getCenteredPositionForViewport(windowSize);
    ImGui.setCursorPos(windowPos.x, windowPos.y);

    // ImVec2 topLeft = new ImVec2();
    // ImGui.getCursorScreenPos(topLeft);
    leftX      = windowPos.x;
    bottomY    = windowPos.y; 
    rightX     = windowPos.x + windowSize.x;
    topY       = windowPos.y + windowSize.y;

    int textureId = Window.getFramebuffer().getTextureId();
    ImGui.image(textureId, windowSize.x, windowSize.y, 0, 1, 1, 0);
    MouseListener.setGameViewportPos(new Vector2f(windowPos.x, windowPos.y));
    MouseListener.setGameViewportSize(new Vector2f(windowSize.x, windowSize.y));
    ImGui.end();
  }

  public boolean getWantCaptureMouse() {
    return MouseListener.getX() >= leftX   && 
           MouseListener.getX() <= rightX  && 
           MouseListener.getY() >= bottomY &&
           MouseListener.getY() <= topY;
  }

  private ImVec2 getLargestSizeForViewport() {
    ImVec2 windowSize = new ImVec2();
    ImGui.getContentRegionAvail(windowSize);

    float aspectWidth  = windowSize.x;
    float aspectHeight = aspectWidth / Window.getTargetAspectRatio();
    if (aspectHeight > windowSize.y) {
      aspectHeight = windowSize.y;
      aspectWidth  = aspectHeight * Window.getTargetAspectRatio();
    }
    return new ImVec2(aspectWidth, aspectHeight);
  }

  private ImVec2 getCenteredPositionForViewport(ImVec2 aspectSize) {
    ImVec2 windowSize = new ImVec2();
    ImGui.getContentRegionAvail(windowSize);
    
    float viewportX = (windowSize.x / 2f) - (aspectSize.x / 2f); 
    float viewportY = (windowSize.y / 2f) - (aspectSize.y / 2f);
 
    return new ImVec2(viewportX + ImGui.getCursorPosX(), viewportY + ImGui.getCursorPosY());
  }
}
