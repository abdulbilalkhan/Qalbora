package com.meriibadat.Adapters;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.viewpager.widget.PagerAdapter;

import com.meriibadat.Activity.ui.home.HomeFragment;
import com.meriibadat.Model.Timing;
import com.meriibadat.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;

public class NamajViewPagerAdapter extends PagerAdapter {

    Activity context;
    LayoutInflater mLayoutInflater;
    openAllNamaztime openAllNamaztime;
    ArrayList<Timing> namajTimeClasses = new ArrayList<Timing>();

    public NamajViewPagerAdapter(Activity activity,openAllNamaztime openAllNamaztime, ArrayList<Timing> namajTimeClasses) {
        this.context =activity;
        this.openAllNamaztime = openAllNamaztime;
        this.namajTimeClasses = namajTimeClasses;
        mLayoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return namajTimeClasses.size();
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view.equals(object);
    }

    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, final int position) {
        // inflating the item.xml
        View itemView = mLayoutInflater.inflate(R.layout.item_namaj_time_ui, container, false);
        TextView namazNameTv = itemView.findViewById(R.id.namazNameTv);
        TextView namazTimeTv = itemView.findViewById(R.id.namazTimeTv);
        TextView azanTimeTv = itemView.findViewById(R.id.aazaanTimetv);
        TextView namazTimeEndsTv = itemView.findViewById(R.id.namazTimeEndsTV);


        itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                openAllNamaztime.openDialog();
            }
        });

        Timing namazTiming = namajTimeClasses.get(position);

        namazNameTv.setText(namazTiming.getNamazName());
        SimpleDateFormat inputDateFormat = new SimpleDateFormat("HH:mm:ss");
        SimpleDateFormat outputDateFormat = new SimpleDateFormat("hh:mm a");
        try {
            Date namajTime = inputDateFormat.parse(namazTiming.getJamaatAt());
            Date aazanTime = inputDateFormat.parse(namazTiming.getAzaanAt());
            Date namajEndTime = inputDateFormat.parse(namazTiming.getEndAt());
            namazTimeTv.setText(outputDateFormat.format(namajTime));
            azanTimeTv.setText(outputDateFormat.format(aazanTime));
            namazTimeEndsTv.setText(outputDateFormat.format(namajEndTime));

        } catch (ParseException e) {
            e.printStackTrace();
        }


        // Adding the View
        Objects.requireNonNull(container).addView(itemView);

        return itemView;
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {


        container.removeView((CardView) object);
    }

    public interface openAllNamaztime {
        public void openDialog();
    }
}
