package com.coffee.reservation.entity;

public class Seat {
    private Long id;
    private String seatNo;
    private int row;
    private int col;
    private String area;
    private String status;

    public Seat() {}

    public Seat(Long id, String seatNo, int row, int col, String area, String status) {
        this.id = id;
        this.seatNo = seatNo;
        this.row = row;
        this.col = col;
        this.area = area;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSeatNo() { return seatNo; }
    public void setSeatNo(String seatNo) { this.seatNo = seatNo; }
    public int getRow() { return row; }
    public void setRow(int row) { this.row = row; }
    public int getCol() { return col; }
    public void setCol(int col) { this.col = col; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
