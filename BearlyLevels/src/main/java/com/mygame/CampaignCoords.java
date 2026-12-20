/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import java.util.ArrayList;
import java.util.List;

public class CampaignCoords {
    private int campaignLevel;
    private int index;
    private CampaingnCoordsType type;

    // Optional explicit starting point in world space (JME-free for server/JSON)
    private Float x;
    private Float y;
    private Float z;

    // Height offset above terrain surface for pixel-derived waypoints
    private float yOffset = 25f;

    // Optional initial look-at target in world space
    private Float lookAtX;
    private Float lookAtY;
    private Float lookAtZ;

    // Curve & flight configuration
    private String curveType = "BEZIER"; // "BEZIER" or "CATMULL_ROM"
    private float curveTension = 0.5f;
    private int sampleCount = 150;
    private float flightDuration = 15.0f;
    private boolean closedLoop = false;

    // Ordered 1px-dot pixel coordinates from the campaign heightmap image
    private List<DotCoord> dots = new ArrayList<>();

    public CampaignCoords() {
    }

    public CampaignCoords(int campaignLevel, int index, CampaingnCoordsType type,
                          Float x, Float y, Float z,
                          Float lookAtX, Float lookAtY, Float lookAtZ) {
        this.campaignLevel = campaignLevel;
        this.index = index;
        this.type = type;
        this.x = x;
        this.y = y;
        this.z = z;
        this.lookAtX = lookAtX;
        this.lookAtY = lookAtY;
        this.lookAtZ = lookAtZ;
    }

    public int getCampaignLevel() {
        return campaignLevel;
    }

    public void setCampaignLevel(int campaignLevel) {
        this.campaignLevel = campaignLevel;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public CampaingnCoordsType getType() {
        return type;
    }

    public void setType(CampaingnCoordsType type) {
        this.type = type;
    }

    public Float getX() {
        return x;
    }

    public void setX(Float x) {
        this.x = x;
    }

    public Float getY() {
        return y;
    }

    public void setY(Float y) {
        this.y = y;
    }

    public Float getZ() {
        return z;
    }

    public void setZ(Float z) {
        this.z = z;
    }

    public float getYOffset() {
        return yOffset;
    }

    public void setYOffset(float yOffset) {
        this.yOffset = yOffset;
    }

    public Float getLookAtX() {
        return lookAtX;
    }

    public void setLookAtX(Float lookAtX) {
        this.lookAtX = lookAtX;
    }

    public Float getLookAtY() {
        return lookAtY;
    }

    public void setLookAtY(Float lookAtY) {
        this.lookAtY = lookAtY;
    }

    public Float getLookAtZ() {
        return lookAtZ;
    }

    public void setLookAtZ(Float lookAtZ) {
        this.lookAtZ = lookAtZ;
    }

    public String getCurveType() {
        return curveType;
    }

    public void setCurveType(String curveType) {
        this.curveType = curveType;
    }

    public float getCurveTension() {
        return curveTension;
    }

    public void setCurveTension(float curveTension) {
        this.curveTension = curveTension;
    }

    public int getSampleCount() {
        return sampleCount;
    }

    public void setSampleCount(int sampleCount) {
        this.sampleCount = sampleCount;
    }

    public float getFlightDuration() {
        return flightDuration;
    }

    public void setFlightDuration(float flightDuration) {
        this.flightDuration = flightDuration;
    }

    public boolean isClosedLoop() {
        return closedLoop;
    }

    public void setClosedLoop(boolean closedLoop) {
        this.closedLoop = closedLoop;
    }

    public List<DotCoord> getDots() {
        return dots;
    }

    public void setDots(List<DotCoord> dots) {
        this.dots = dots;
    }
}