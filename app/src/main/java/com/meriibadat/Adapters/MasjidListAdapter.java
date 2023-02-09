package com.meriibadat.Adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.meriibadat.Model.MasjidModel;
import com.meriibadat.R;

import java.util.ArrayList;
import java.util.List;

public class MasjidListAdapter extends RecyclerView.Adapter<MasjidListAdapter.ViewHolder> implements Filterable {
    Activity activity;
    SelectMasjid selectMasjid;
    ArrayList<MasjidModel> masjidList = new ArrayList<MasjidModel>();
    ArrayList<MasjidModel> masjidListNew = new ArrayList<MasjidModel>();

    public MasjidListAdapter(Activity activity, ArrayList<MasjidModel> masjidList) {
        this.selectMasjid = (SelectMasjid) activity;
        this.activity = activity;
        this.masjidList = masjidList;
        this.masjidListNew = masjidList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View listItem = layoutInflater.inflate(R.layout.ui_masjid_list_item, parent, false);

        return new ViewHolder(listItem);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        if (masjidList != null || !masjidList.isEmpty()) {
            holder.masjidNameTv.setText(masjidList.get(position).getName());
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selectMasjid.updateMasjidIdInprofile(masjidList.get(position).getId());
            }
        });

    }

    @Override
    public int getItemCount() {
        return masjidList.size();
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @SuppressWarnings("unchecked")
            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                masjidListNew = (ArrayList<MasjidModel>) results.values;
                notifyDataSetChanged();
            }

            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                ArrayList<MasjidModel> filteredResults = null;
                if (constraint.length() == 0) {
                    filteredResults = masjidList;
                } else {
                    filteredResults = getFilteredResults(constraint.toString().toLowerCase());
                }

                FilterResults results = new FilterResults();
                results.values = filteredResults;

                return results;
            }
        };
    }

    protected ArrayList<MasjidModel> getFilteredResults(String constraint) {
        ArrayList<MasjidModel> results = new ArrayList<MasjidModel>();

        for (MasjidModel item : masjidList) {
            if (item.getName().toLowerCase().contains(constraint)) {
                results.add(item);
            }
        }
        return results;
    }


    public class ViewHolder extends RecyclerView.ViewHolder {

        TextView masjidNameTv;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            masjidNameTv = itemView.findViewById(R.id.masjidNameTv);

        }
    }

    public interface SelectMasjid {
        public void updateMasjidIdInprofile(String masjidId);
    }
}
