package com.meriibadat.Adapters;

import android.content.Context;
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

public class NamazAllTimeRvAdapter extends RecyclerView.Adapter<NamazAllTimeRvAdapter.ViewHolder> {


    Context context;

    ArrayList<Timing> namajTimeClasses = new ArrayList<Timing>();

    public NamazAllTimeRvAdapter(Context context, ArrayList<Timing> namajTimeClasses) {
        this.context = context;
        this.namajTimeClasses = namajTimeClasses;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View listItem = layoutInflater.inflate(R.layout.ui_namaztime_item, parent, false);

        return new ViewHolder(listItem);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Timing namazTiming = namajTimeClasses.get(position);

        holder.namazNameTv.setText(namazTiming.getNamazName());
        SimpleDateFormat inputDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        SimpleDateFormat outputDateFormat = new SimpleDateFormat("hh:mm a");
        try {
            Date namajTime = inputDateFormat.parse(namazTiming.getJamaatAt());
            holder.namazTimeTv.setText(outputDateFormat.format(namajTime));

        } catch (ParseException e) {
            e.printStackTrace();
        }

    }

    @Override
    public int getItemCount() {
        return namajTimeClasses.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        TextView namazNameTv;
        TextView namazTimeTv;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            namazNameTv = itemView.findViewById(R.id.namazNameTv);
            namazTimeTv = itemView.findViewById(R.id.namazTimeTv);

        }
    }
}
