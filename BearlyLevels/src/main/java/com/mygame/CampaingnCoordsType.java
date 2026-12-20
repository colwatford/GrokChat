/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package com.mygame;

 enum CampaingnCoordsType {
       LAND("White"),
       MEET("Red"),
        TABLE("Green"),
        SEAT("Blue"),
        COMPLETE("Yellow");
    
	private String colour;
	
        CampaingnCoordsType(String colour) {
            this.colour = colour;
        }

        public String getColour() {
            return colour;
        }
    }