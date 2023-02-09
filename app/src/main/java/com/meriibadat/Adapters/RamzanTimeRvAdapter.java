package com.meriibadat.Adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.meriibadat.Model.Timing;
import com.meriibadat.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class RamzanTimeRvAdapter extends RecyclerView.Adapter<RamzanTimeRvAdapter.ViewHolder> {


    Activity activity;

    ArrayList<Timing> namajTimeClasses = new ArrayList<Timing>();

    public RamzanTimeRvAdapter(Activity context, ArrayList<Timing> namajTimeClasses) {
        this.activity = context;
        this.namajTimeClasses = namajTimeClasses;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View listItem = layoutInflater.inflate(R.layout.ui_ramjan_time_item, parent, false);

        return new ViewHolder(listItem);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Timing ramzanTiming = namajTimeClasses.get(position);

        SimpleDateFormat inputDateFormat = new SimpleDateFormat("HH:mm:ss");
        SimpleDateFormat outputDateFormat = new SimpleDateFormat("hh:mm a");
        SimpleDateFormat inputDateFormat1 = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat outputDateFormat1 = new SimpleDateFormat("dd-MMM");
        try {


            holder.srNotv.setText(ramzanTiming.getDay());

            if (ramzanTiming.getRamzan_date() == null) {
                holder.daytv.setText("XXX");
            } else {
                Date ramjandate = inputDateFormat1.parse(ramzanTiming.getRamzan_date());
                holder.daytv.setText(outputDateFormat1.format(ramjandate));
            }

            if (ramzanTiming.getIftar_start_at() == null) {
                holder.iftarTv.setText("00:00");
            } else {
                Date iftarTime = inputDateFormat.parse(ramzanTiming.getIftar_start_at());
                holder.iftarTv.setText(outputDateFormat.format(iftarTime));
            }
            if (ramzanTiming.getIftar_start_at() == null) {
                holder.sehrTv.setText("00:00");
            } else {
                Date seharTime = inputDateFormat.parse(ramzanTiming.getSehri_end_at());
                holder.sehrTv.setText(outputDateFormat.format(seharTime));
            }


        } catch (ParseException e) {
            e.printStackTrace();
        }

    }

    @Override
    public int getItemCount() {
        return namajTimeClasses.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        TextView srNotv, daytv, iftarTv, sehrTv;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            srNotv = itemView.findViewById(R.id.ramzanNotv);
            daytv = itemView.findViewById(R.id.dayTv);
            iftarTv = itemView.findViewById(R.id.iftarTimeTv);
            sehrTv = itemView.findViewById(R.id.sehrTimeTv);

        }
    }
}
