/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

/**
 *
 * @author colin
 */
public class CampaignMapData {
     private int campaignLevel;
	  private int index;
	  private CampaingnCoordsType campaingnCoordsType;
	  private int mapX;
	  private int mapY;
	  
	  public CampaignMapData() {}

	  public int getCampaignLevel() {
		  return campaignLevel;
	  }

	  public int getIndex() {
		  return index;
	  }

	  public CampaingnCoordsType getCampaingnCoordsType() {
		  return campaingnCoordsType;
	  }

	  public int getMapX() {
		  return mapX;
	  }

	  public int getMapY() {
		  return mapY;
	  }

	  public void setCampaignLevel(int campaignLevel) {
		  this.campaignLevel = campaignLevel;
	  }

	  public void setIndex(int index) {
		  this.index = index;
	  }

	  public void setCampaingnCoordsType(CampaingnCoordsType campaingnCoordsType) {
		  this.campaingnCoordsType = campaingnCoordsType;
	  }

	  public void setMapX(int mapX) {
		  this.mapX = mapX;
	  }

	  public void setMapY(int mapY) {
		  this.mapY = mapY;
	  };
	  
	  
}
