package com.example.agrcltr_prctc;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ViewStatus extends AppCompatActivity implements AdapterView.OnItemClickListener {

    SharedPreferences sh;
    ListView lst;
    ProgressBar pb;
    ArrayList<String> image,price,item_name,iid,status,quantity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_status);

        sh = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        lst = findViewById(R.id.stlst);

        pb = findViewById(R.id.progressBar);


        String url ="http://"+sh.getString("ip", "") + ":5000/view_status";
        RequestQueue queue = Volley.newRequestQueue(ViewStatus.this);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {


                // Display the response string.
                Log.d("+++++++++++++++++",response);
                try{
                    pb.setVisibility(View.GONE);
//                    Toast.makeText(Feedback.this, response, Toast.LENGTH_SHORT).show();
                    JSONArray ar=new JSONArray(response);

                    image = new ArrayList<>();
                    price = new ArrayList<>();
                    item_name = new ArrayList<>();
                    status = new ArrayList<>();
                    iid = new ArrayList<>();
                    quantity = new ArrayList<>();

                    for(int i=0;i<ar.length();i++)
                    {
                        JSONObject jo=ar.getJSONObject(i);
                        image.add(jo.getString("image"));
                        price.add(jo.getString("price"));
                        item_name.add(jo.getString("item"));
                        status.add(jo.getString("status"));
                        iid.add(jo.getString("r_id"));
                        quantity.add(jo.getString("qty"));
                    }

//                            ArrayAdapter<String> ad=new ArrayAdapter<>(Feedback.this,android.R.layout.simple_list_item_1,name);
//                            sp.setAdapter(ad);
//                            sp.setOnItemSelectedListener(Feedback.this);

                    lst.setAdapter(new CustomStatus(ViewStatus.this,item_name,image,price,status));
                    lst.setOnItemClickListener(ViewStatus.this);

                } catch (Exception e) {
                    Log.d("=========", e.toString());
                }
            }

        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Toast.makeText(ViewStatus.this, "err"+error, Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("lid", sh.getString("lid",""));
                return params;
            }
        };
        queue.add(stringRequest);






    }

    @Override
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

        String status2 = status.get(i);

        if (status2.equalsIgnoreCase("pending"))
        {
            Toast.makeText(this, "Your request is not yet Reviewed by farmer", Toast.LENGTH_SHORT).show();
        }
        else if (status2.equalsIgnoreCase("accept"))
        {
            Intent ii = new Intent(getApplicationContext(),Payment.class);
            ii.putExtra("price",price.get(i));
            ii.putExtra("rid",iid.get(i));
            ii.putExtra("qty",quantity.get(i));
            startActivity(ii);
        }
        else if (status2.equalsIgnoreCase("reject"))
        {
            Toast.makeText(this, "Your Request has been rejected by farmer", Toast.LENGTH_SHORT).show();
        }
        else
        {
            Toast.makeText(this, "Already payed", Toast.LENGTH_SHORT).show();
        }

    }

    @Override
    public void onBackPressed() {
        Intent i = new Intent(getApplicationContext(),UserHome.class);
        startActivity(i);
    }
}