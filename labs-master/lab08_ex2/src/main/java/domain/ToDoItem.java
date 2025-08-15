/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package domain;

import java.io.Serializable;

/**
 *
 * @author lorbj721
 */
public class ToDoItem implements Serializable {
	
	private String name;
	private String description;
	private Boolean urgent;
	
	public ToDoItem() {}
	
	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		this.name = name;
	}
	
	public String getDescription() {
		return description;
	}
	
	public void setDescription(String description) {
		this.description = description;
	}
	
	public Boolean getUrgent() {
		return urgent;
	}
	
	public void setUrgent(Boolean urgent) {
		this.urgent = urgent;
	}
	
	@Override
	public String toString() {
		return "ToDoItem{name=" + name + ",description=" + description + "urgent=" + urgent + '}';
	}
	
}
