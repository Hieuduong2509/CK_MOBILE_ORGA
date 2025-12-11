package com.example.final_add_new_ticket;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.final_add_new_ticket.Network.ApiClient;
import com.example.final_add_new_ticket.Network.ApiResponse;
import com.example.final_add_new_ticket.Network.ApiService;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddEventFragment extends Fragment {

    // ======== PHẦN 1: TẠO EVENT ========
    private TextInputEditText edtEventName, edtLocation, edtDate, edtTime, edtDesc;
    private TextInputEditText edtTotalTickets;
    private ShapeableImageView imgEventBanner;
    private Button btnCreateEvent;

    // Base64 banner event
    private String eventPosterBase64 = null;

    private AutoCompleteTextView autoCompleteEvent;
    private TextInputEditText edtGuestName, edtGuestContact;
    private ShapeableImageView imgGuestAvatar;
    private Button btnAddGuest;

    // Base64 avatar inviter
    private String guestAvatarBase64 = null;

    private ArrayList<String> eventNamesForDropdown = new ArrayList<>();
    private HashMap<String, String> eventMap = new HashMap<>();
    private ArrayAdapter<String> dropdownAdapter;

    private static final int PICK_BANNER = 101;
    private static final int PICK_GUEST = 102;
    private AutoCompleteTextView dropdownGuestRole;
    private ArrayList<String> roleNameList = new ArrayList<>();
    private HashMap<String, String> roleMap = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.activity_add_event, container, false);
        dropdownGuestRole = v.findViewById(R.id.dropdownGuestRole);
        loadRoleDropdownFromAPI();

        edtEventName = v.findViewById(R.id.edtEventName);
        edtLocation = v.findViewById(R.id.edtLocation);
        edtDate = v.findViewById(R.id.edtDate);
        edtTime = v.findViewById(R.id.edtTime);
        edtDesc = v.findViewById(R.id.edtDesc);
        edtTotalTickets = v.findViewById(R.id.edtTotalTickets);
        imgEventBanner = v.findViewById(R.id.imgEventBanner);
        btnCreateEvent = v.findViewById(R.id.btnCreateEvent);

        autoCompleteEvent = v.findViewById(R.id.autoCompleteEvent);
        edtGuestName = v.findViewById(R.id.edtGuestName);

        edtGuestContact = v.findViewById(R.id.edtGuestContact);
        imgGuestAvatar = v.findViewById(R.id.imgGuestAvatar);
        btnAddGuest = v.findViewById(R.id.btnAddGuest);

        setupDateTimePickers();
        loadEventDropdownFromAPI();

        imgEventBanner.setOnClickListener(v1 -> openGallery(PICK_BANNER));
        imgGuestAvatar.setOnClickListener(v12 -> openGallery(PICK_GUEST));
        btnCreateEvent.setOnClickListener(v13 -> {
            if (validateEventInput()) createEventToServer();
        });
        btnAddGuest.setOnClickListener(v14 -> {
            if (!validateGuestInput()) return;

            String selectedEvent = autoCompleteEvent.getText().toString();
            String eventId = eventMap.get(selectedEvent);

            if (eventId == null) {
                Toast.makeText(getContext(), "Event not found!", Toast.LENGTH_SHORT).show();
                return;
            }

            String roleName = dropdownGuestRole.getText().toString();
            String roleId = roleMap.get(roleName);

            Inviters inviter = new Inviters();
            inviter.setFullName(edtGuestName.getText().toString());
            inviter.setRoleId(roleId);
            inviter.setEmail(edtGuestContact.getText().toString());
            inviter.setFollower(0);
            inviter.setImage(guestAvatarBase64);

            checkInviterExists(inviter, eventId);
        });



        return v;
    }

    private void checkInviterExists(Inviters inviter, String eventId) {

        ApiClient.getApiService().findInviterByEmail(inviter.getEmail())
                .enqueue(new Callback<ApiResponse<Inviters>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Inviters>> call, Response<ApiResponse<Inviters>> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                            String inviterId = response.body().getData().getInviterId();
                            assignInviter(inviterId, eventId);
                            return;
                        }
                        createInviterThenAssign(inviter, eventId);
                    }
                    @Override
                    public void onFailure(Call<ApiResponse<Inviters>> call, Throwable t) {
                        // Nếu có lỗi -> cứ tạo mới
                        createInviterThenAssign(inviter, eventId);
                    }
                });
    }
    private void openGallery(int code) {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, code);
    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != getActivity().RESULT_OK || data == null) return;

        Uri uri = data.getData();

        try {
            InputStream is = requireContext().getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(is);

            if (requestCode == PICK_BANNER) {
                imgEventBanner.setImageURI(uri);
                eventPosterBase64 = encodeBase64(bitmap);
            }

            if (requestCode == PICK_GUEST) {
                imgGuestAvatar.setImageURI(uri);
                guestAvatarBase64 = encodeBase64(bitmap);
            }

        } catch (Exception e) {
            Toast.makeText(getContext(), "Failed to load image", Toast.LENGTH_SHORT).show();
        }
    }
    private void loadRoleDropdownFromAPI() {

        ApiClient.getApiService().getAllRoles()
                .enqueue(new Callback<ApiResponse<List<Role>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<List<Role>>> call,
                                           Response<ApiResponse<List<Role>>> response) {

                        if (!response.isSuccessful() || response.body() == null) return;

                        List<Role> roles = response.body().getData();

                        roleNameList.clear();
                        roleMap.clear();

                        for (Role r : roles) {
                            roleNameList.add(r.getRoleName());
                            roleMap.put(r.getRoleName(), r.getRoleId());
                        }

                        ArrayAdapter<String> adapter =
                                new ArrayAdapter<>(getContext(),
                                        android.R.layout.simple_dropdown_item_1line,
                                        roleNameList);

                        dropdownGuestRole.setAdapter(adapter);
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<Role>>> call, Throwable t) {

                    }
                });
    }

    private String encodeBase64(Bitmap bm) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bm.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        return Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);
    }
    private void createEventToServer() {
        SharedPreferences prefs = requireContext().getSharedPreferences("USER_DATA", Context.MODE_PRIVATE);
        String organizerId = prefs.getString("USER_ID", null);
        if (organizerId == null) {
            Toast.makeText(getContext(), "Lỗi: Không tìm thấy organizer_id", Toast.LENGTH_SHORT).show();
            return;
        }
        Event e = new Event();
        e.setOrganizerId(organizerId);
        e.setName(edtEventName.getText().toString());
        e.setDescription(edtDesc.getText().toString());
        e.setPlace(edtLocation.getText().toString());
        e.setDate(edtDate.getText().toString() + "T00:00:00.000Z");
        e.setTime(edtTime.getText().toString() + ":00");
        e.setPrice("0");
        e.setStatus("active");
        e.setPosterBase64(eventPosterBase64);
        ApiClient.getApiService().createEvent(e)
                .enqueue(new Callback<ApiResponse<Event>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Event>> call, Response<ApiResponse<Event>> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(getContext(), "Event Created!", Toast.LENGTH_SHORT).show();
                            loadEventDropdownFromAPI();
                            clearEventForm();
                        }
                    }
                    @Override
                    public void onFailure(Call<ApiResponse<Event>> call, Throwable t) {
                        Toast.makeText(getContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void clearEventForm() {
        edtEventName.setText("");
        edtLocation.setText("");
        edtDate.setText("");
        edtTime.setText("");
        edtDesc.setText("");
        edtTotalTickets.setText("");
        imgEventBanner.setImageResource(R.drawable.ic_add);
        eventPosterBase64 = null;
    }

    private void createInviterThenAssign(Inviters inviter, String eventId) {

        ApiClient.getApiService().createInviter(inviter)
                .enqueue(new Callback<ApiResponse<Inviters>>() {

                    @Override
                    public void onResponse(Call<ApiResponse<Inviters>> call, Response<ApiResponse<Inviters>> response) {

                        if (!response.isSuccessful()) {
                            try {
                                String err = response.errorBody().string();
                                Gson gson = new Gson();
                                Log.e("JSON_SENT", gson.toJson(inviter));
                                Log.e(inviter.getInviterId()," "+eventId);
                                Log.e("DEBUG_SEND_INVITER",
                                        "name=" + inviter.getFullName() +
                                                ", email=" + inviter.getEmail() +
                                                ", role=" + inviter.getRoleId() +
                                                ", image=" + (inviter.getImage() != null));

                            } catch (Exception e) { }

                            Toast.makeText(getContext(), "Inviter failed: check log", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String inviterId = response.body().getData().getInviterId();

                        assignInviter(inviterId, eventId);
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<Inviters>> call, Throwable t) {
                        Toast.makeText(getContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void assignInviter(String inviterId, String eventId) {

        Log.e("DEBUG_ASSIGN", "inviterId=" + inviterId + " eventId=" + eventId);

        InviterEventRequest req = new InviterEventRequest(inviterId, eventId);
        Log.e("DEBUG_ASSIGN_JSON", new Gson().toJson(req));

        ApiClient.getApiService().addInviterToEvent(req)
                .enqueue(new Callback<ApiResponse<InviterEvent>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<InviterEvent>> call,
                                           Response<ApiResponse<InviterEvent>> response) {

                        Log.e("DEBUG_ASSIGN_RESPONSE_CODE", response.code() + "");
                        try {
                            Log.e("DEBUG_ASSIGN_RESPONSE", new Gson().toJson(response.body()));
                        } catch (Exception ex) {}

                        if (!response.isSuccessful() || response.body() == null) {
                            Log.e("DEBUG_ASSIGN_ERROR", response.errorBody().toString());
                        }

                        Toast.makeText(getContext(), "Inviter Added!", Toast.LENGTH_SHORT).show();
                        clearGuestForm();
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<InviterEvent>> call, Throwable t) {
                        Log.e("DEBUG_ASSIGN_FAIL", t.getMessage());
                    }
                });
    }

    private void clearGuestForm() {
        edtGuestName.setText("");

        dropdownGuestRole.setText("");   // ✔ Dùng dropdown
        edtGuestContact.setText("");
        imgGuestAvatar.setImageResource(R.drawable.ic_add);
        guestAvatarBase64 = null;
    }

    private void loadEventDropdownFromAPI() {

        ApiClient.getApiService().getAllEvents()
                .enqueue(new Callback<ApiResponse<List<Event>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<List<Event>>> call,
                                           Response<ApiResponse<List<Event>>> response) {

                        if (!response.isSuccessful() || response.body() == null) return;

                        List<Event> events = response.body().getData();

                        eventNamesForDropdown.clear();
                        eventMap.clear();

                        for (Event e : events) {
                            eventNamesForDropdown.add(e.getName());
                            eventMap.put(e.getName(), e.getId());
                        }

                        dropdownAdapter = new ArrayAdapter<>(getContext(),
                                android.R.layout.simple_dropdown_item_1line,
                                eventNamesForDropdown);

                        autoCompleteEvent.setAdapter(dropdownAdapter);
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<Event>>> call, Throwable t) { }
                });
    }
    private boolean validateEventInput() {
        return !edtEventName.getText().toString().trim().isEmpty();
    }

    private boolean validateGuestInput() {

        if (edtGuestName.getText().toString().trim().isEmpty()) {
            edtGuestName.setError("Required");
            return false;
        }

        if (guestAvatarBase64 == null) {
            Toast.makeText(getContext(), "Please select guest avatar!", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (dropdownGuestRole.getText().toString().trim().isEmpty()) {
            dropdownGuestRole.setError("Select role");
            return false;
        }
        return true;
    }

    private void setupDateTimePickers() {

        edtDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(getContext(), (dp, y, m, d) -> {
                edtDate.setText(y + "-" + (m + 1) + "-" + d);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        edtTime.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(getContext(), (tp, h, m) -> {
                edtTime.setText(String.format("%02d:%02d", h, m));
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        });
    }
}
