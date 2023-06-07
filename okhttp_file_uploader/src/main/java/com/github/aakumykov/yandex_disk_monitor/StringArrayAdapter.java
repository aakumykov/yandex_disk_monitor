package com.github.aakumykov.yandex_disk_monitor;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.msg.LogMsg;

import java.util.List;

class StringArrayAdapter extends ArrayAdapter<LogMsg> {

    private final LayoutInflater mLayoutInflater;
    @LayoutRes
    private final int mLayoutResId;
    private final List<LogMsg> mLogMsgList;

    public StringArrayAdapter(@NonNull Context context, int resource, @NonNull List<LogMsg> objects) {
        super(context, resource, objects);

        mLayoutInflater = LayoutInflater.from(context);
        mLayoutResId = resource;
        mLogMsgList = objects;
    }

    @NonNull @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

        ViewHolder viewHolder;
        if (null == convertView) {
            convertView = mLayoutInflater.inflate(mLayoutResId, parent, false);
            viewHolder = new ViewHolder(convertView);
            convertView.setTag(viewHolder);
        }
        else {
            viewHolder = (ViewHolder) convertView.getTag();
        }

        LogMsg logMsg = mLogMsgList.get(position);

        viewHolder.textView.setText(logMsg.getText());
        viewHolder.textView.setTextColor(convertView.getResources().getColor(logMsg.getColorId()));

        return convertView;
    }

    public void refresh() {
        notifyDataSetChanged();
    }

    private static class ViewHolder {
        final TextView textView;
        public ViewHolder(@NonNull View view) {
            textView = view.findViewById(R.id.message_text);
        }
    }
}
