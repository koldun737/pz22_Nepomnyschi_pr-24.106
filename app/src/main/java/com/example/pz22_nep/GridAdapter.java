package com.example.pz22_nep;

import android.content.Context;
import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.Collections;

public class GridAdapter extends BaseAdapter {

    private Context mContext;
    private int mCols, mRows;
    private ArrayList<String> arrPict;
    private String pictureCollection;
    private Resources mRes;

    // Состояния ячеек
    public enum Status {CELL_OPEN, CELL_CLOSE, CELL_DELETE}
    private ArrayList<Status> arrStatus;

    // Для подсчета открытых ячеек
    private ArrayList<Integer> openPositions;

    public GridAdapter(Context context, int cols, int rows) {
        this.mContext = context;
        this.mCols = cols;
        this.mRows = rows;
        this.arrPict = new ArrayList<>();
        this.arrStatus = new ArrayList<>();
        this.openPositions = new ArrayList<>();

        // Префикс набора картинок
        this.pictureCollection = "animal";
        this.mRes = mContext.getResources();

        makePictArray();
        closeAllCells();
    }

    private void makePictArray() {
        arrPict.clear();
        int totalCells = mCols * mRows;
        int pairsCount = totalCells / 2;

        for (int i = 0; i < pairsCount; i++) {
            arrPict.add(pictureCollection + i);
            arrPict.add(pictureCollection + i);
        }
        Collections.shuffle(arrPict);
    }

    private void closeAllCells() {
        arrStatus.clear();
        for (int i = 0; i < mCols * mRows; i++) {
            arrStatus.add(Status.CELL_CLOSE);
        }
        openPositions.clear();
    }

    public void restartGame() {
        makePictArray();
        closeAllCells();
        notifyDataSetChanged();
    }

    public void openCell(int position) {
        if (arrStatus.get(position) != Status.CELL_DELETE &&
                arrStatus.get(position) != Status.CELL_OPEN) {
            arrStatus.set(position, Status.CELL_OPEN);
            openPositions.add(position);
            notifyDataSetChanged();
        }
    }

    public boolean checkAndProcessMatch() {
        if (openPositions.size() < 2) return false;

        int first = openPositions.get(0);
        int second = openPositions.get(1);

        if (arrPict.get(first).equals(arrPict.get(second))) {
            // Найдена пара - удаляем
            arrStatus.set(first, Status.CELL_DELETE);
            arrStatus.set(second, Status.CELL_DELETE);
            openPositions.clear();
            notifyDataSetChanged();
            return true;
        } else {
            // Не совпали - закрываем
            arrStatus.set(first, Status.CELL_CLOSE);
            arrStatus.set(second, Status.CELL_CLOSE);
            openPositions.clear();
            notifyDataSetChanged();
            return false;
        }
    }

    public boolean isCellOpen(int position) {
        return arrStatus.get(position) == Status.CELL_OPEN;
    }

    public boolean isCellDeleted(int position) {
        return arrStatus.get(position) == Status.CELL_DELETE;
    }

    public int getOpenPositionsCount() {
        return openPositions.size();
    }

    public boolean checkGameOver() {
        for (Status status : arrStatus) {
            if (status != Status.CELL_DELETE) {
                return false;
            }
        }
        return true;
    }

    public int getFoundPairsCount() {
        int count = 0;
        for (Status status : arrStatus) {
            if (status == Status.CELL_DELETE) count++;
        }
        return count / 2;
    }

    @Override
    public int getCount() {
        return mCols * mRows;
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ImageView view;

        if (convertView == null) {
            view = new ImageView(mContext);
            view.setAdjustViewBounds(true);
            int size = mContext.getResources().getDisplayMetrics().widthPixels / 6;
            view.setLayoutParams(new ViewGroup.LayoutParams(size, size));
            view.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        } else {
            view = (ImageView) convertView;
        }

        switch (arrStatus.get(position)) {
            case CELL_OPEN:
                int drawableId = mRes.getIdentifier(
                        arrPict.get(position), "drawable", mContext.getPackageName()
                );
                view.setImageResource(drawableId);
                break;
            case CELL_CLOSE:
                view.setImageResource(R.drawable.close);
                break;
            default:
                view.setImageResource(R.drawable.none);
        }

        return view;
    }
}