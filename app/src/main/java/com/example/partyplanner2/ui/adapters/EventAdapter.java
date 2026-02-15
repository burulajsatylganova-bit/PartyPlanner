package com.example.partyplanner2.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.partyplanner2.R;
import com.example.partyplanner2.data.Event;
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.VH> {

    public interface OnEventClickListener {
        void onEventClick(Event event);
    }

    private final List<Event> events = new ArrayList<>();
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yy", Locale.getDefault());

    private long myUserId = 1;
    private final Set<Long> invitedEventIds = new HashSet<>();
    private OnEventClickListener listener;

    public void setMyUserId(long id) {
        myUserId = id;
        notifyDataSetChanged();
    }

    public void setInvitedEventIds(List<Long> ids) {
        invitedEventIds.clear();
        if (ids != null) invitedEventIds.addAll(ids);
        notifyDataSetChanged();
    }

    public void setOnEventClickListener(OnEventClickListener l) {
        listener = l;
    }

    public void setEvents(List<Event> list) {
        events.clear();
        if (list != null) events.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Event e = events.get(position);

        h.tvTitle.setText(e.title);
        h.tvDate.setText(sdf.format(e.dateMillis));

        // роль
        if (e.organizerId == myUserId) {
            h.chipRole.setText("Я организатор");
            h.chipRole.setVisibility(View.VISIBLE);
        } else if (invitedEventIds.contains(e.id)) {
            h.chipRole.setText("Я приглашён");
            h.chipRole.setVisibility(View.VISIBLE);
        } else {
            h.chipRole.setVisibility(View.GONE);
        }

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEventClick(e);
        });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDate, tvInfo;
        Chip chipRole;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDate  = itemView.findViewById(R.id.tvDate);
            tvInfo  = itemView.findViewById(R.id.tvInfo);
            chipRole = itemView.findViewById(R.id.chipRole);
        }
    }
}
