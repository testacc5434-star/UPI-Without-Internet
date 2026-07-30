package com.payplus.app.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.payplus.app.databinding.ItemMeshDeviceBinding;

import java.util.ArrayList;
import java.util.List;

public class MeshDeviceAdapter extends RecyclerView.Adapter<MeshDeviceAdapter.ViewHolder> {

    public static class DeviceRow {
        public final String deviceId;
        public final int packetCount;
        public final boolean bridge;

        public DeviceRow(String deviceId, int packetCount, boolean bridge) {
            this.deviceId = deviceId;
            this.packetCount = packetCount;
            this.bridge = bridge;
        }
    }

    private final List<DeviceRow> items = new ArrayList<>();

    public void submit(List<DeviceRow> rows) {
        items.clear();
        items.addAll(rows);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMeshDeviceBinding binding = ItemMeshDeviceBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemMeshDeviceBinding binding;

        ViewHolder(ItemMeshDeviceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(DeviceRow row) {
            binding.deviceName.setText(row.deviceId);
            binding.packetCount.setText(row.packetCount + " packet(s)");
            binding.deviceRole.setText(row.bridge ? "Bridge — has 4G when online" : "Offline relay");
        }
    }
}
