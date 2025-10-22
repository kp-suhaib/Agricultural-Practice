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
import android.widget.Spinner;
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

public class Payment extends AppCompatActivity {

    TextView t1;
    Button b1;
    EditText e1,e2,e3;
    Spinner sp;
    SharedPreferences sh;
    int total=0;
    String bank[] = {"sbi","hdfc","canara","icici","pnb","kgb","fedaralbank"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        sh = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        b1 = findViewById(R.id.button11);
        sp = findViewById(R.id.spinner3);
        e1 = findViewById(R.id.editTextNumber);
        e2 = findViewById(R.id.editTextNumber2);
        e3 = findViewById(R.id.editTextNumber8);
        t1 = findViewById(R.id.textView27);

        try {
            int qty = Integer.parseInt(getIntent().getStringExtra("qty"));

            int price = Integer.parseInt(getIntent().getStringExtra("price"));

             total = qty * price;
//            Toast.makeText(Payment.this, "I+++++"+total, Toast.LENGTH_SHORT).show();
            t1.setText(total+"");
        }
        catch (Exception e)
        {
            Toast.makeText(Payment.this, "I+++++"+e, Toast.LENGTH_SHORT).show();

        }

        ArrayAdapter<String> ad=new ArrayAdapter<>(Payment.this,android.R.layout.simple_list_item_1,bank);
        sp.setAdapter(ad);


        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String acc = e1.getText().toString();
                String ifsc = e2.getText().toString();
                String pin = e3.getText().toString();
                String bnk = sp.getSelectedItem().toString();

                RequestQueue queue = Volley.newRequestQueue(Payment.this);
                String url = "http://" + sh.getString("ip", "") + ":5000/pay";
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Display the response string.
                        Log.d("+++++++++++++++++", response);
                        try {
                            JSONObject json = new JSONObject(response);
                            String res = json.getString("task");
//                            Toast.makeText(Login.this, ""+response, Toast.LENGTH_SHORT).show();

                            if (res.equalsIgnoreCase("invalid")) {

                                Toast.makeText(Payment.this, "Invalid information's, Please provide valid information's", Toast.LENGTH_SHORT).show();

                            }
                            else if (res.equalsIgnoreCase("insuff"))
                            {
                                Toast.makeText(Payment.this, "Insufficient Balance", Toast.LENGTH_SHORT).show();
                            }

                            else if (res.equalsIgnoreCase("success"))
                            {
                                Toast.makeText(Payment.this, "Payment Successful", Toast.LENGTH_SHORT).show();
                                Intent i = new Intent(getApplicationContext(),UserHome.class);
                                startActivity(i);
                            }

                            else {

                                Toast.makeText(Payment.this, "Error", Toast.LENGTH_SHORT).show();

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
                        params.put("pin", pin);
                        params.put("id", sh.getString("lid",""));
                        params.put("acc", acc);
                        params.put("ifsc", ifsc);
                        params.put("bank", bnk);
                        params.put("rid", getIntent().getStringExtra("rid"));
//                        params.put("amount", getIntent().getStringExtra("price"));
                        params.put("amount", Integer.toString(total));

                        return params;
                    }
                };
                queue.add(stringRequest);


            }
        });


    }

    @Override
    public void onBackPressed() {
        Intent i = new Intent(getApplicationContext(),ViewStatus.class);
        startActivity(i);
    }
}