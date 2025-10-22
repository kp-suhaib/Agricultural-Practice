package com.example.agrcltr_prctc;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class SendComplaintAndViewReply extends AppCompatActivity {


    SharedPreferences sh;
    Button b1;
    EditText e1;
    ListView lst;

    ArrayList<String> complaint, date, reply;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_complaint_and_view_reply);


        sh = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());

        b1 = findViewById(R.id.button9);
        e1 = findViewById(R.id.editTextTextPersonName14);
        lst = findViewById(R.id.lst3);


        String url ="http://"+sh.getString("ip", "") + ":5000/view_reply";
        RequestQueue queue = Volley.newRequestQueue(SendComplaintAndViewReply.this);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {


                // Display the response string.
                Log.d("+++++++++++++++++",response);
                try {

                    JSONArray ar=new JSONArray(response);
                    complaint = new ArrayList<>();
                    date = new ArrayList<>();
                    reply = new ArrayList<>();

                    for(int i=0;i<ar.length();i++)
                    {

                        JSONObject jo=ar.getJSONObject(i);
                        complaint.add(jo.getString("complaint"));
                        date.add(jo.getString("date"));
                        reply.add(jo.getString("replay"));


                    }

//                    ArrayAdapter<String> ad=new ArrayAdapter<>(AskDoubtsAndViewReply.this,android.R.layout.simple_list_item_1,expert);
//                    sp.setAdapter(ad);
//                    sp.setOnItemSelectedListener(SendComplaintAndViewReply.this);

                    lst.setAdapter(new Custom3(SendComplaintAndViewReply.this,complaint,date,reply));
//                    lst.setOnItemClickListener(Prescription.this);

                } catch (Exception e) {
                    Log.d("=========", e.toString());
                }


            }

        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Toast.makeText(SendComplaintAndViewReply.this, "err"+error, Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();

                params.put("id", sh.getString("lid",""));

                return params;
            }
        };
        queue.add(stringRequest);



        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String complaint = e1.getText().toString();

                if (complaint.equalsIgnoreCase(""))
                {
                    e1.setError("Please enter your complaint");
                    e1.requestFocus();
                }
                else
                {

                    RequestQueue queue = Volley.newRequestQueue(SendComplaintAndViewReply.this);
                    String url = "http://" + sh.getString("ip", "") + ":5000/send_complaint";
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            // Display the response string.
                            Log.d("+++++++++++++++++", response);
                            try {
                                JSONObject json = new JSONObject(response);
                                String res = json.getString("task");
//                            Toast.makeText(Login.this, ""+response, Toast.LENGTH_SHORT).show();

                                if (res.equalsIgnoreCase("valid")) {

                                    Toast.makeText(SendComplaintAndViewReply.this, "Successful", Toast.LENGTH_SHORT).show();
                                    Intent i = new Intent(getApplicationContext(), SendComplaintAndViewReply.class);
                                    startActivity(i);

                                } else {

                                    Toast.makeText(SendComplaintAndViewReply.this, "Error", Toast.LENGTH_SHORT).show();

                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }


                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {


                            Toast.makeText(getApplicationContext(), "Error" + error, Toast.LENGTH_LONG).show();
                        }
                    }) {
                        @Override
                        protected Map<String, String> getParams() {
                            Map<String, String> params = new HashMap<String, String>();
                            params.put("complaint", complaint);
                            params.put("id", sh.getString("lid",""));

                            return params;
                        }
                    };
                    queue.add(stringRequest);
                }
            }
        });




    }

    @Override
    public void onBackPressed() {
        Intent i = new Intent(getApplicationContext(),UserHome.class);
        startActivity(i);
    }
}