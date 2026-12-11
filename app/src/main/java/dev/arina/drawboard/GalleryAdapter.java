package dev.arina.drawboard;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class GalleryAdapter
        extends RecyclerView.Adapter<GalleryAdapter.DrawingHolder> {

    private final List<DrawingEntity> drawings =
            new ArrayList<>();

    private final OnDrawingListener listener;

    public interface OnDrawingListener {

        void onOpen(DrawingEntity drawing);

        void onDelete(DrawingEntity drawing);
    }

    public GalleryAdapter(OnDrawingListener listener) {

        this.listener = listener;
    }

    public void setDrawings(List<DrawingEntity> items) {

        drawings.clear();
        drawings.addAll(items);

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DrawingHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_drawing,
                        parent,
                        false
                );

        return new DrawingHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull DrawingHolder holder,
            int position) {

        DrawingEntity drawing = drawings.get(position);

        holder.tvName.setText(drawing.name);

        SimpleDateFormat formatter =
                new SimpleDateFormat(
                        "dd MMM yyyy, HH:mm",
                        Locale.getDefault()
                );

        holder.tvDate.setText(
                formatter.format(
                        new Date(drawing.createdAt)
                )
        );

        holder.ivDrawing.setImageDrawable(null);

        try {

            holder.ivDrawing.setImageURI(
                    Uri.parse(drawing.imageUri)
            );

        } catch (Exception e) {

            holder.ivDrawing.setImageResource(
                    android.R.drawable.ic_menu_gallery
            );
        }

        holder.itemView.setOnClickListener(v -> {

            listener.onOpen(drawing);
        });

        holder.btnDelete.setOnClickListener(v -> {

            listener.onDelete(drawing);
        });
    }

    @Override
    public int getItemCount() {

        return drawings.size();
    }

    static class DrawingHolder
            extends RecyclerView.ViewHolder {

        ImageView ivDrawing;

        TextView tvName;
        TextView tvDate;

        Button btnDelete;

        public DrawingHolder(@NonNull View itemView) {

            super(itemView);

            ivDrawing = itemView.findViewById(
                    R.id.ivDrawing
            );

            tvName = itemView.findViewById(
                    R.id.tvDrawingName
            );

            tvDate = itemView.findViewById(
                    R.id.tvDrawingDate
            );

            btnDelete = itemView.findViewById(
                    R.id.btnDelete
            );
        }
    }
}