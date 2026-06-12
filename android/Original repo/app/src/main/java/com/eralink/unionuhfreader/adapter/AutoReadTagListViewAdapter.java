package com.eralink.unionuhfreader.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;


import com.eralink.unionuhfreader.bean.EPCBean;
import com.jiayuan.casher.R;

import java.util.List;

public class AutoReadTagListViewAdapter extends BaseAdapter {
    private final List<EPCBean> epcBeanList;
    private final LayoutInflater layoutInflater;

    private boolean hide_pc_column = false;
    private boolean hide_epc_column = false;
    private boolean hide_rssi_column = false;
    private boolean hide_tid_column = false;
    private boolean hide_user_column = false;

    public AutoReadTagListViewAdapter(Context context, List<EPCBean> epcBeanList) {
        this.layoutInflater = LayoutInflater.from(context);
        this.epcBeanList = epcBeanList;
    }

    @Override
    public int getCount() {
        return epcBeanList.size();
    }

    @Override
    public Object getItem(int position) {
        return epcBeanList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View view, ViewGroup parent) {
        TagListView tagListView;
        if (view == null){
            view = layoutInflater.inflate(R.layout.auto_read_tag_item,parent,false);
            tagListView = new TagListView();
            tagListView.tvIndex = view.findViewById(R.id.tv_number);
            tagListView.tvReaderId = view.findViewById(R.id.tv_reader_id);
            tagListView.tvPC = view.findViewById(R.id.tv_pc);
            tagListView.tvEPC = view.findViewById(R.id.tv_epc);
            tagListView.tvRssi = view.findViewById(R.id.tv_rssi);
            tagListView.tvCount = view.findViewById(R.id.tv_count);
            tagListView.tvTid = view.findViewById(R.id.tv_tid);
            tagListView.tvUser = view.findViewById(R.id.tv_user);
            tagListView.tvAnt = view.findViewById(R.id.tv_ant);
            view.setTag(tagListView);
        }
        else {
            tagListView = (TagListView) view.getTag();
        }

        tagListView.tvIndex.setText(String.valueOf(epcBeanList.get(position).getIndex() + 1));
        tagListView.tvReaderId.setText(String.valueOf(epcBeanList.get(position).getReaderId()));
        tagListView.tvPC.setText(epcBeanList.get(position).getPC());
        tagListView.tvEPC.setText(epcBeanList.get(position).getEPC());
        tagListView.tvRssi.setText(epcBeanList.get(position).getRssi());
        tagListView.tvTid.setText(epcBeanList.get(position).getTid());
        tagListView.tvUser.setText(epcBeanList.get(position).getUser());
        tagListView.tvAnt.setText(String.valueOf(epcBeanList.get(position).getAnt() + 1));
        tagListView.tvCount.setText(String.valueOf(epcBeanList.get(position).getCount()));

        tagListView.tvPC.setVisibility(hide_pc_column ? View.GONE : View.VISIBLE);
        tagListView.tvEPC.setVisibility(hide_epc_column ? View.GONE : View.VISIBLE);
        tagListView.tvRssi.setVisibility(hide_rssi_column ? View.GONE : View.VISIBLE);
        tagListView.tvTid.setVisibility(hide_tid_column ? View.GONE : View.VISIBLE);
        tagListView.tvUser.setVisibility(hide_user_column ? View.GONE : View.VISIBLE);

        return view;
    }

    public void setHidePCColumn(boolean hide_pc_column) {
        this.hide_pc_column = hide_pc_column;
    }

    public void setHideEpcColumn(boolean hide_epc_column) {
        this.hide_epc_column = hide_epc_column;
    }

    public void setHideRssiColumn(boolean hide_rssi_column) {
        this.hide_rssi_column = hide_rssi_column;
    }

    public void setHideTidColumn(boolean hide_tid_column) {
        this.hide_tid_column = hide_tid_column;
    }

    public void setHideUserColumn(boolean hide_user_column) {
        this.hide_user_column = hide_user_column;
    }

    static class TagListView {
        public TextView tvReaderId;
        public TextView tvIndex;
        public TextView tvPC;
        public TextView tvEPC;
        public TextView tvAnt;
        public TextView tvRssi;
        public TextView tvTid;
        public TextView tvUser;
        public TextView tvCount;
    }
}
