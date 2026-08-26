package com.example.rezervacijahotela;

import java.io.Serializable;

/**
 * Podatkovni model za sobo.
 * Implementira Serializable za prenos med aktivnostmi.
 */
public class Room implements Serializable {
    private int id; // Edinstven identifikator sobe
    private String roomNumber; // Številka sobe (npr. "101")
    private String roomType; // Tip sobe (npr. "Enoposteljna", "Apartma")
    private double price; // Cena na noč
    private String status; // Trenutni status sobe (npr. "Na voljo")

    /**
     * Prazen konstruktor.
     */
    public Room() {}

    /**
     * Konstruktor z vsemi parametri.
     */
    public Room(int id, String roomNumber, String roomType, double price, String status) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.price = price;
        this.status = status;
    }

    // Getterji in setterji z opisi

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
