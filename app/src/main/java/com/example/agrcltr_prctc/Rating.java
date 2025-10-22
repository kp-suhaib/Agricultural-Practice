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
import android.widget.ListView;
import android.widget.RatingBar;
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

public class Rating extends AppCompatActivity implements AdapterView.OnItemSelectedListener {

    RatingBar r1;
    Button b1;
    ListView lst;
    Spinner sp;

    ArrayList<String>name,id,farmer,rating,date;
    SharedPreferences sh;

    String farmer_id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rating);

        r1 = findViewById(R.id.ratingBar);
        sp = findViewById(R.id.spinner2);
        b1 = findViewById(R.id.button7);
        lst = findViewById(R.id.lstr);
        sh = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());


        String url ="http://"+sh.getString("ip", "") + ":5000/view_farmer";
        RequestQueue queue = Volley.newRequestQueue(Rating.this);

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

                    ArrayAdapter<String> ad=new ArrayAdapter<>(Rating.this,android.R.layout.simple_list_item_1,name);
                    sp.setAdapter(ad);
                    sp.setOnItemSelectedListener(Rating.this);

//                    lst.setAdapter(new Custom3(Feedback.this,farmer,feedback,date));
//                    lst.setOnItemClickListener(Prescription.this);

                } catch (Exception e) {
                    Log.d("=========", e.toString());
                }
            }

        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Toast.makeText(Rating.this, "err"+error, Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                return params;
            }
        };
        queue.add(stringRequest);






        String url2 ="http://"+sh.getString("ip", "") + ":5000/view_rating";
        StringRequest stringRequest2 = new StringRequest(Request.Method.POST, url2,new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {


                // Display the response string.
                Log.d("+++++++++++++++++",response);
                try{
//                    Toast.makeText(Feedback.this, ""+response, Toast.LENGTH_SHORT).show();
                    JSONArray ar=new JSONArray(response);

                    farmer = new ArrayList<>();
                    rating = new ArrayList<>();
                    date = new ArrayList<>();

                    for(int i=0;i<ar.length();i++)
                    {
                        JSONObject jo=ar.getJSONObject(i);
                        farmer.add(jo.getString("firstname")+jo.getString("lastname"));
                        date.add(jo.getString("date"));
                        rating.add(jo.getString("rating"));
                    }
//
//                     ArrayAdapter<String> ad=new ArrayAdapter<>(Feedback.this,android.R.layout.simple_list_item_1,name);
//                    sp.setAdapter(ad);

                    lst.setAdapter(new Custom3(Rating.this,farmer,rating,date));
//                    lst.setOnItemClickListener(Prescription.this);

                } catch (Exception e) {
                    Log.d("=========", e.toString());
                }
            }

        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Toast.makeText(Rating.this, "err"+error, Toast.LENGTH_SHORT).show();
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

                String rate= String.valueOf(r1.getRating());

                RequestQueue queue = Volley.newRequestQueue(Rating.this);
                String url = "http://" + sh.getString("ip", "") + ":5000/send_rating";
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

                                Toast.makeText(Rating.this, "Successful", Toast.LENGTH_SHORT).show();
                                Intent i = new Intent(getApplicationContext(), Rating.class);
                                startActivity(i);

                            } else {

                                Toast.makeText(Rating.this, "Error", Toast.LENGTH_SHORT).show();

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
                        params.put("rating", rate);
                        params.put("id", sh.getString("lid",""));
                        params.put("fid", farmer_id);

                        return params;
                    }
                };
                queue.add(stringRequest);



            }

        });


    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
        farmer_id = id.get(i);
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }

    @Override
    public void onBackPressed() {
        Intent i = new Intent(getApplicationContext(),UserHome.class);
        startActivity(i);
    }
}