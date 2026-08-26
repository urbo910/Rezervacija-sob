package com.example.rezervacijahotela;

/**
 * Podatkovni model za rezervacijo.
 * Vsebuje informacije o gostu, sobi in trajanju bivanja.
 */
public class Reservation {
    private int id; // Edinstven identifikator rezervacije
    private String guestName; // Ime in priimek gosta
    private int roomId; // ID sobe, ki je rezervirana
    private String roomNumber; // Številka sobe (za lažji prikaz v zgodovini)
    private String checkInDate; // Datum prijave (format: YYYY-MM-DD)
    private String checkOutDate; // Datum odjave (format: YYYY-MM-DD)
    private String reservationStatus; // Status rezervacije (npr. "Potrjeno")

    /**
     * Prazen konstruktor.
     */
    public Reservation() {}

    /**
     * Konstruktor z vsemi parametri.
     */
    public Reservation(int id, String guestName, int roomId, String roomNumber, String checkInDate, String checkOutDate, String reservationStatus) {
        this.id = id;
        this.guestName = guestName;
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.reservationStatus = reservationStatus;
    }

    // Getterji in setterji z opisi

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getCheckInDate() { return checkInDate; }
    public void setCheckInDate(String checkInDate) { this.checkInDate = checkInDate; }

    public String getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(String checkOutDate) { this.checkOutDate = checkOutDate; }

    public String getReservationStatus() { return reservationStatus; }
    public void setReservationStatus(String reservationStatus) { this.reservationStatus = reservationStatus; }
}
