package com.eralink.unionuhfreader.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;

import com.bumptech.glide.Glide;
import com.eralink.unionuhfreader.bean.StoreBanner;
import com.jiayuan.casher.R;

import java.util.List;

public class EmptyVPAdapter extends PagerAdapter {
    private Context mContext;
    private List<String> mEmptyData; // 空数据时ViewPager的展示内容

    public EmptyVPAdapter(Context context, List<String> emptyData) {
        this.mContext = context;
        this.mEmptyData = emptyData;
    }

    @Override
    public int getCount() {
        return mEmptyData == null ? 0 : mEmptyData.size();
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }

    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, int position) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.item_empty_vp, container, false);
        ImageView img=view.findViewById(R.id.banner_img);
        Glide.with(mContext).load(mEmptyData.get(position)).placeholder(mContext.getResources().getDrawable(R.mipmap.logo)).into(img);
        container.addView(view);
        return view;
    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        container.removeView((View) object);
    }
}
