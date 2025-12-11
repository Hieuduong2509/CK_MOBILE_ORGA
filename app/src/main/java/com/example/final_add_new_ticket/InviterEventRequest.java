package com.example.final_add_new_ticket;

public class InviterEventRequest {
    private String inviterId;
    private String eventId;

    public InviterEventRequest(String inviterId, String eventId) {
        this.inviterId = inviterId;
        this.eventId = eventId;
    }
}
