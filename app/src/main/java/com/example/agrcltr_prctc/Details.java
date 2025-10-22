package com.example.agrcltr_prctc;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.StrictMode;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class Details extends AppCompatActivity {

    SharedPreferences sh;
    TextView t1,t2,t3,t4;
    ImageView img;
    EditText e1;
    Button b1;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        sh = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        t1 = findViewById(R.id.textView17);
        t2 = findViewById(R.id.textView21);
        t3 = findViewById(R.id.textView22);
        t4 = findViewById(R.id.textView24);
        b1 = findViewById(R.id.button12);
        e1 = findViewById(R.id.editTextTextPersonName16);
        img = findViewById(R.id.imageView2);


        t1.setText(getIntent().getStringExtra("item"));
        t2.setText(getIntent().getStringExtra("details"));
        t3.setText(getIntent().getStringExtra("price"));
        t4.setText(getIntent().getStringExtra("name"));


        if(android.os.Build.VERSION.SDK_INT>9)
        {
            StrictMode.ThreadPolicy policy=new StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(policy);
        }

        java.net.URL thumb_u;

        try {

            //thumb_u = new java.net.URL("http://192.168.43.57:5000/static/photo/flyer.jpg");

            thumb_u = new java.net.URL("http://"+sh.getString("ip","")+":5000/static/uploads/"+getIntent().getStringExtra("image"));
            Drawable thumb_d = Drawable.createFromStream(thumb_u.openStream(), "src");
            img.setImageDrawable(thumb_d);

        }
        catch (Exception e)
        {
            Log.d("errsssssssssssss",""+e);
        }


        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String qty = e1.getText().toString();

                if (qty.equalsIgnoreCase(""))
                {
                    e1.setError("Required");
                    e1.requestFocus();
                }
                else {

                    RequestQueue queue = Volley.newRequestQueue(Details.this);
                    String url = "http://" + sh.getString("ip", "") + ":5000/send_request";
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

                                    Toast.makeText(Details.this, "Successful", Toast.LENGTH_SHORT).show();
                                    Intent i = new Intent(getApplicationContext(), UserHome.class);
                                    startActivity(i);

                                } else {

                                    Toast.makeText(Details.this, "Error", Toast.LENGTH_SHORT).show();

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
                            params.put("iid", getIntent().getStringExtra("id"));
                            params.put("id", sh.getString("lid", ""));
                            params.put("qty", qty);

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
        Intent i = new Intent(getApplicationContext(),SearchItem.class);
        startActivity(i);
    }
}