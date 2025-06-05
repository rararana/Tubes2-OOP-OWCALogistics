package com.labpro.enums;

public enum Status {
    WaitingConfirm("Menunggu Konfirmasi", "Paket menunggu konfirmasi kurir"),
    Proceed("Diproses", "Paket sedang diproses oleh kurir"),
    WaitingCourier("Menunggu Kurir", "Paket sedang menunggu kurir"),
    Sent("Dikirim", "Paket sedang dikirim oleh kurir"),
    Arrived("Tiba di tujuan", "Paket sudah sampai di tujuan"),
    Failed("Gagal", "Paket gagal dikirim");

    private final String status;
    private final String message;
    Status(String status, String message) {
        this.status = status;
        this.message = message;
    }
    public String getString() {
        return status;
    }
    public String getMessage() {
        return message;
    }
}