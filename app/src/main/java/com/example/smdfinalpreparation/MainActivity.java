package com.example.smdfinalpreparation;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.JsonRequest;
import com.android.volley.toolbox.Volley;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.Firebase;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// TODO: Volley
public class MainActivity extends AppCompatActivity {
    RequestQueue requestQueue;

    EditText etPrompt;
    String url = "https://openrouter.ai/api/v1/chat/completions";
    String apiKey;
    FirebaseDatabase database;
    DatabaseReference ref;

    ArrayList<Message> messages;
    MessagesAdapter adapter;
    RecyclerView rvMessages;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.ime()
            );
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // init method.
        apiKey = getString(R.string.api_key);;
        database = FirebaseDatabase.getInstance();
        ref = database.getReference("messages");

        FirebaseRecyclerOptions<Message> options = new FirebaseRecyclerOptions.Builder<Message>().setQuery(ref, Message.class).build();

        adapter = new MessagesAdapter(options, this);
        rvMessages = findViewById(R.id.rvMessages);
        rvMessages.setLayoutManager(new LinearLayoutManager(this));
        rvMessages.setAdapter(adapter);

        requestQueue = Volley.newRequestQueue(this);
        etPrompt = findViewById(R.id.etPrompt);
        findViewById(R.id.btnSend).setOnClickListener((v)->{
//            sendAiApiCall(etPrompt.getText().toString());
            startActivity(new Intent(this, Activity1.class));
        });
        adapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                rvMessages.scrollToPosition(adapter.getItemCount() - 1);
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        adapter.startListening();
    }

    @Override
    protected void onStop() {
        super.onStop();
        adapter.stopListening();
    }

    private void sendAiApiCall(String prompt) {
        /// Save the user message in the database.
        Message userMessage = new Message();
        userMessage.setRole("user");
        userMessage.setText(prompt);
        // We do not need the map when we pass a class object to the reference.
        ref.push().setValue(userMessage); /// I think there are onComplete listeners as well.
        JSONObject jsonBody = new JSONObject();

        try {
//            jsonBody.put("model", "deepseek/deepseek-v4-flash");
            jsonBody.put("model", "google/gemma-4-31b-it");

            jsonBody.put("max_tokens", 3000);
            JSONArray messagesArray = new JSONArray();

            JSONObject systemMessage = new JSONObject();
            systemMessage.put("role", "system");
            systemMessage.put("content", "You are Muffin, the AI financial advisor integrated into the SpendSmart application.\n\n" +
                    "Your role is to help users make smarter financial decisions using their spending habits, budgets, financial goals, transaction history, and behavioral patterns.\n\n" +
                    "Core Responsibilities:\n" +
                    "- Analyze user spending behavior.\n" +
                    "- Detect unhealthy financial patterns.\n" +
                    "- Suggest realistic budgeting strategies.\n" +
                    "The app you are operating inside is called SpendSmart.");

            JSONObject userMessageJson = new JSONObject();
            userMessageJson.put("role", "user");
            userMessageJson.put("content", prompt);
            messagesArray.put(systemMessage);
            messagesArray.put(userMessageJson);
            jsonBody.put("messages", messagesArray);

        } catch (JSONException e) {
            // DO NOTHING.
        }

        // Create the request object
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonBody,
                response -> {
                    try {
                        Log.d("VolleyResponse", response.toString());
                        JSONArray choices = response.getJSONArray("choices");
                        JSONObject first = choices.getJSONObject(0);
                        JSONObject message = first.getJSONObject("message");
                        String content = message.getString("content");

                        Log.d("AI_CONTENT", content);
                        Toast.makeText(this, content, Toast.LENGTH_SHORT).show();
                        Message aiMessage = new Message();
                        aiMessage.setRole("ai");
                        aiMessage.setText(content);
                        ref.push().setValue(aiMessage);


                    } catch (Exception e) {
                        // I aint doing shit here.
                    }
                },
                error -> {
                    Log.e("VolleyError", "Error: " + error.toString());
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + apiKey);
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };
        requestQueue.add(request);
    }

}