package com.petcare.shen.dto;

public class SlotStatusDTO {
    private String time;
    private boolean booked; // true = bận/khóa, false = trống

    public SlotStatusDTO(String time, boolean booked) {
        this.time = time;
        this.booked = booked;
    }

    // Getter Setter
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public boolean isBooked() { return booked; }
    public void setBooked(boolean booked) { this.booked = booked; }
}