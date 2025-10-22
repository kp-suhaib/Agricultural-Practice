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
import android.widget.ProgressBar;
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

public class SearchItem extends AppCompatActivity implements AdapterView.OnItemClickListener {

    SharedPreferences sh;
    EditText e1;
    Button b1;
    ListView lst;
    ArrayList<String>image,item_name,details,price,iid,f_name;
    ProgressBar pb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_item);

        lst = findViewById(R.id.srlst);
        sh = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        b1 = findViewById(R.id.button10);
        e1 = findViewById(R.id.editTextTextPersonName15);

//        pb = findViewById(R.id.progressBar);
//        pb.setVisibility(View.GONE);


        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String item = e1.getText().toString();

//                pb.setVisibility(View.VISIBLE);


                String url ="http://"+sh.getString("ip", "") + ":5000/search_item";
                RequestQueue queue = Volley.newRequestQueue(SearchItem.this);

                StringRequest stringRequest = new StringRequest(Request.Method.POST, url,new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {


                        // Display the response string.
                        Log.d("+++++++++++++++++",response);
                        try{
//                            pb.setVisibility(View.GONE);
//                    Toast.makeText(SearchItem.this, response, Toast.LENGTH_SHORT).show();
                            JSONArray ar=new JSONArray(response);

                            image = new ArrayList<>();
                            f_name = new ArrayList<>();
                            price = new ArrayList<>();
                            item_name = new ArrayList<>();
                            details = new ArrayList<>();
                            iid = new ArrayList<>();

                            for(int i=0;i<ar.length();i++)
                            {
                                JSONObject jo=ar.getJSONObject(i);
                                image.add(jo.getString("image"));
                                f_name.add(jo.getString("firstname")+" "+jo.getString("lastname"));
                                price.add(jo.getString("price"));
                                item_name.add(jo.getString("item"));
                                details.add(jo.getString("details"));
                                iid.add(jo.getString("i_id"));
                            }

//                            ArrayAdapter<String> ad=new ArrayAdapter<>(Feedback.this,android.R.layout.simple_list_item_1,name);
//                            sp.setAdapter(ad);
//                            sp.setOnItemSelectedListener(Feedback.this);

                    lst.setAdapter(new Custom4(SearchItem.this,item_name,image,price));
                    lst.setOnItemClickListener(SearchItem.this);

                        } catch (Exception e) {
                            Log.d("=========", e.toString());
                        }
                    }

                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        Toast.makeText(SearchItem.this, "err"+error, Toast.LENGTH_SHORT).show();
                    }
                }) {
                    @Override
                    protected Map<String, String> getParams() {
                        Map<String, String> params = new HashMap<>();
                        params.put("search", item);
                        return params;
                    }
                };
                queue.add(stringRequest);



            }
        });

    }

    @Override
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
        Intent ii = new Intent(getApplicationContext(),Details.class);
        ii.putExtra("item",item_name.get(i));
        ii.putExtra("price",price.get(i));
        ii.putExtra("image",image.get(i));
        ii.putExtra("details",details.get(i));
        ii.putExtra("id",iid.get(i));
        ii.putExtra("name",f_name.get(i));
        startActivity(ii);
    }

    @Override
    public void onBackPressed() {
        Intent i = new Intent(getApplicationContext(),UserHome.class);
        startActivity(i);
    }
}