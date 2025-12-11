package com.example.final_add_new_ticket;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.final_add_new_ticket.Network.ApiClient;
import com.example.final_add_new_ticket.Network.ApiResponse;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BuyerListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ParticipantAdapter adapter;
    private List<Participant> buyerList = new ArrayList<>();

    private Button btnExportExcel, btnExportPdf;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buyer_list);

        recyclerView = findViewById(R.id.recyclerBuyerList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnExportExcel = findViewById(R.id.btnExportExcel);
        btnExportPdf = findViewById(R.id.btnExportPdf);

        String eventId = getIntent().getStringExtra("EVENT_ID");
        Log.d("BuyerList", "Event ID received = " + eventId);

        loadBuyers(eventId);

        btnExportExcel.setOnClickListener(v -> exportToExcel(buyerList));
        btnExportPdf.setOnClickListener(v -> exportToPDF(buyerList));

        Toolbar toolbar = findViewById(R.id.toolbarBuyer);
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(R.drawable.arrow_back_24dp_e3e3e3_fill0_wght400_grad0_opsz24);
        toolbar.setNavigationOnClickListener(v -> finish());

    }

    private void loadBuyers(String eventId) {
        ApiClient.getApiService().getParticipants(eventId)
                .enqueue(new Callback<ApiResponse<List<Participant>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<List<Participant>>> call,
                                           Response<ApiResponse<List<Participant>>> response) {

                        if (!response.isSuccessful() || response.body() == null) return;

                        buyerList = response.body().getData();
                        adapter = new ParticipantAdapter(buyerList);
                        recyclerView.setAdapter(adapter);
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<Participant>>> call, Throwable t) {
                        Toast.makeText(BuyerListActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void exportToExcel(List<Participant> list) {
        try {
            Workbook wb = new HSSFWorkbook();
            Sheet sheet = wb.createSheet("Participants");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Name");
            header.createCell(1).setCellValue("Phone");
            header.createCell(2).setCellValue("Seat");
            header.createCell(3).setCellValue("Quantity");
            header.createCell(4).setCellValue("Order Amount");

            int rowIndex = 1;

            for (Participant p : list) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(p.getFull_name());
                row.createCell(1).setCellValue(p.getPhone());
                row.createCell(2).setCellValue(p.getSeat_name());
                row.createCell(3).setCellValue(p.getQuantity());
                row.createCell(4).setCellValue(p.getTotal_amount());
            }

            File file = new File(getExternalFilesDir(null), "buyers_list.xls");

            FileOutputStream os = new FileOutputStream(file);
            wb.write(os);
            os.close();

            Toast.makeText(this, "Excel saved: " + file.getPath(), Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Excel export failed!", Toast.LENGTH_SHORT).show();
        }
    }


    private void exportToPDF(List<Participant> list) {
        try {
            PdfDocument pdf = new PdfDocument();
            Paint paint = new Paint();

            PdfDocument.PageInfo pageInfo =
                    new PdfDocument.PageInfo.Builder(595, 842, 1).create();

            PdfDocument.Page page = pdf.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            paint.setTextSize(18);
            canvas.drawText("Buyer List", 40, 50, paint);

            paint.setTextSize(14);
            int y = 100;

            for (Participant p : list) {

                String text = p.getFull_name() + " | " +
                        p.getPhone() + " | " +
                        p.getSeat_name() + " x" + p.getQuantity();

                canvas.drawText(text, 40, y, paint);
                y += 25;

                if (y > 780) {
                    pdf.finishPage(page);
                    page = pdf.startPage(pageInfo);
                    canvas = page.getCanvas();
                    y = 50;
                }
            }

            pdf.finishPage(page);

            File file = new File(getExternalFilesDir(null), "buyers_list.pdf");
            pdf.writeTo(new FileOutputStream(file));
            pdf.close();

            Toast.makeText(this, "PDF saved: " + file.getPath(), Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "PDF export failed!", Toast.LENGTH_SHORT).show();
        }
    }

}
