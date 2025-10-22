package com.example.agrcltr_prctc;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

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

public class Feedback extends AppCompatActivity implements AdapterView.OnItemSelectedListener {


    SharedPreferences sh;
    EditText e1;
    Button b1;
    ListView lst;
    ArrayList<String> feedback,date,farmer,name,id;
    Spinner sp;
    String farmer_id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        sh = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        lst = findViewById(R.id.lst2);
        b1 = findViewById(R.id.button8);
        e1 = findViewById(R.id.editTextTextPersonName7);
        sp = findViewById(R.id.spinner);




        String url ="http://"+sh.getString("ip", "") + ":5000/view_farmer";
        RequestQueue queue = Volley.newRequestQueue(Feedback.this);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {


                // Display the response string.
                Log.d("+++++++++++++++++",response);
                try{
//                    Toast.makeText(Feedback.this, response, Toast.LENGTH_SHORT).show();
                    JSONArray ar=new JSONArray(response);

                    name = new ArrayList<>();
                    id = new ArrayList<>();

                    for(int i=0;i<ar.length();i++)
                    {
                        JSONObject jo=ar.getJSONObject(i);
                        name.add(jo.getString("firstname")+jo.getString("lastname"));
                        id.add(jo.getString("l_id"));
                    }

                     ArrayAdapter<String> ad=new ArrayAdapter<>(Feedback.this,android.R.layout.simple_list_item_1,name);
                    sp.setAdapter(ad);
                    sp.setOnItemSelectedListener(Feedback.this);

//                    lst.setAdapter(new Custom3(Feedback.this,farmer,feedback,date));
//                    lst.setOnItemClickListener(Prescription.this);

                } catch (Exception e) {
                    Log.d("=========", e.toString());
                }
            }

        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Toast.makeText(Feedback.this, "err"+error, Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                return params;
            }
        };
        queue.add(stringRequest);


        String url2 ="http://"+sh.getString("ip", "") + ":5000/view_feedback";
        StringRequest stringRequest2 = new StringRequest(Request.Method.POST, url2,new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {


                // Display the response string.
                Log.d("+++++++++++++++++",response);
                try{
//                    Toast.makeText(Feedback.this, ""+response, Toast.LENGTH_SHORT).show();
                    JSONArray ar=new JSONArray(response);

                    farmer = new ArrayList<>();
                    feedback = new ArrayList<>();
                    date = new ArrayList<>();

                    for(int i=0;i<ar.length();i++)
                    {
                        JSONObject jo=ar.getJSONObject(i);
                        farmer.add(jo.getString("firstname")+jo.getString("lastname"));
                        date.add(jo.getString("date"));
                        feedback.add(jo.getString("feedback"));
                    }
//
//                     ArrayAdapter<String> ad=new ArrayAdapter<>(Feedback.this,android.R.layout.simple_list_item_1,name);
//                    sp.setAdapter(ad);

                    lst.setAdapter(new Custom3(Feedback.this,farmer,feedback,date));
//                    lst.setOnItemClickListener(Prescription.this);

                } catch (Exception e) {
                    Log.d("=========", e.toString());
                }
            }

        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Toast.makeText(Feedback.this, "err"+error, Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("lid",sh.getString("lid",""));
                return params;
            }
        };
        queue.add(stringRequest2);







        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String feed = e1.getText().toString();

                if (feed.equalsIgnoreCase(""))
                {
                    e1.setError("Please enter your doubt");
                    e1.requestFocus();
                }
                else {


                    RequestQueue queue = Volley.newRequestQueue(Feedback.this);
                    String url = "http://" + sh.getString("ip", "") + ":5000/send_feedback";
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

                                    Toast.makeText(Feedback.this, "Successful", Toast.LENGTH_SHORT).show();
                                    Intent i = new Intent(getApplicationContext(), Feedback.class);
                                    startActivity(i);

                                } else {

                                    Toast.makeText(Feedback.this, "Error", Toast.LENGTH_SHORT).show();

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
                            params.put("feedback", feed);
                            params.put("id", sh.getString("lid",""));
                            params.put("fid", farmer_id);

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

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
        farmer_id = id.get(i);
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }
}