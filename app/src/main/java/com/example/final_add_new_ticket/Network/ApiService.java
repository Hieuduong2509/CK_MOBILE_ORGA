package com.example.final_add_new_ticket.Network;

import com.example.final_add_new_ticket.Event;
import com.example.final_add_new_ticket.InviterEvent;
import com.example.final_add_new_ticket.InviterEventRequest;
import com.example.final_add_new_ticket.Inviters;
import com.example.final_add_new_ticket.Organizer;
import com.example.final_add_new_ticket.Participant;
import com.example.final_add_new_ticket.Role;
import com.example.final_add_new_ticket.SeatType;
import com.example.final_add_new_ticket.SeatTypeResponseWrapper;
import com.example.final_add_new_ticket.Ticket;
import com.example.final_add_new_ticket.User;
import com.example.final_add_new_ticket.UserRequest;
import com.example.final_add_new_ticket.UserResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.DELETE;
import retrofit2.http.Path;
import retrofit2.http.Body;
import retrofit2.http.Query;

public interface ApiService {

    // ================= Users =================
    @GET("/api/users")
    Call<ApiResponse<List<User>>> getUsers();
    @GET("/api/Users")
    Call<UserResponse> getAllUsers();
    @GET("/api/users/{id}")
    Call<ApiResponse<User>> getUserById(@Path("id") String userId);

    @POST("/api/users/create-ctv")
    Call<ApiResponse<User>> createUser(@Body User user);

    @PUT("/api/users/{id}")
    Call<ApiResponse<User>> updateUser(@Path("id") String userId, @Body UserRequest user);

    @DELETE("/api/users/{id}")
    Call<ApiResponse<Void>> deleteUser(@Path("id") String userId);

    @GET("API/organizers/user/{userId}")
    Call<ApiResponse<Organizer>> getOrganizerByUserId(@Path("userId") String userId);

    // ================= Events =================
    @GET("/api/events")
    Call<ApiResponse<List<Event>>> getAllEvents();

    @GET("/api/events/{id}")
    Call<ApiResponse<Event>> getEventById(@Path("id") String eventId);
    @GET("/api/events/{id}/inviters")
    Call<ApiResponse<Event>> findInviterByEventId(@Path("id") String eventId);
    @POST("/api/events")
    Call<ApiResponse<Event>> createEvent(@Body Event event);

    @PUT("/api/events/{id}")
    Call<ApiResponse<Event>> updateEvent(@Path("id") String eventId, @Body Event event);

    @DELETE("/api/events/{id}")
    Call<ApiResponse<Void>> deleteEvent(@Path("id") String eventId);
    @GET("API/events/user/{userId}")
    Call<ApiResponse<List<Event>>> getEventsByUserId(@Path("userId") String userId);


    // ================= Tickets =================
    @GET("/api/tickets")
    Call<ApiResponse<List<Ticket>>> getTickets();

    @GET("/api/tickets/{id}")
    Call<ApiResponse<Ticket>> getTicketById(@Path("id") String ticketId);

    @POST("/api/tickets")
    Call<ApiResponse<Ticket>> createTicket(@Body Ticket ticket);

    @PUT("/api/tickets/{id}")
    Call<ApiResponse<Ticket>> updateTicket(@Path("id") String ticketId, @Body Ticket ticket);

    @DELETE("/api/tickets/{id}")
    Call<ApiResponse<Void>> deleteTicket(@Path("id") String ticketId);

    // ================= Invinters =================

    @GET("/api/inviters/find/{id}")
    Call<ApiResponse<Inviters>> getInviters(@Path("id") String inviter_id);

    @GET("/api/events-inviters/get-inviters-by-event/{id}")
    Call<ApiResponse<List<InviterEvent>>> getInviterByEventId(@Path("id") String eventId);

    @POST("/api/events-inviters/assign")
    Call<ApiResponse<InviterEvent>> addInviterToEvent(@Body InviterEventRequest request);

    @POST("/api/inviters")
    Call<ApiResponse<Inviters>> createInviter(@Body Inviters inviter);

    @GET("/api/roles")
    Call<ApiResponse<List<Role>>> getAllRoles();

    @GET("/api/inviters/find")
    Call<ApiResponse<Inviters>> findInviterByEmail(@Query("email") String email);

    // ================= Seats =================
// Lấy danh sách seat types của event
    @GET("/api/events/{eventId}/seats")
    Call<ApiResponse<SeatTypeResponseWrapper>> getSeatTypes(
            @Path("eventId") String eventId
    );

    @POST("/api/events/{eventId}/seats")
    Call<ApiResponse<List<SeatType>>> addSeatType(
            @Path("eventId") String eventId,
            @Body List<SeatType> seatList
    );

    @PUT("/api/events/{eventId}/seats/{seatTypeId}")
    Call<ApiResponse<SeatType>> updateSeatType(
            @Path("eventId") String eventId,
            @Path("seatTypeId") String seatTypeId,
            @Body SeatType seatType
    );

    @DELETE("/api/events/{eventId}/seats/{seatTypeId}")
    Call<ApiResponse<SeatType>> deleteSeatType(
            @Path("eventId") String eventId,
            @Path("seatTypeId") String seatTypeId
    );


    @GET("/api/events/{eventId}/participants")
    Call<ApiResponse<List<Participant>>> getParticipants(@Path("eventId") String eventId);


}
