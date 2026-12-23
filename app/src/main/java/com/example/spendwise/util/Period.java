package com.example.spendwise.util;

import java.util.Calendar;

//khoang thoi gian theo ngay, tuan (bat dau thu hai) hoac thang
public class Period {

    public static final int DAY = 0;
    public static final int WEEK = 1;
    public static final int MONTH = 2;

    private int mode;
    private final Calendar anchor = Calendar.getInstance();

    public Period(int mode, long time) {
        this.mode = mode;
        anchor.setTimeInMillis(time);
    }

    public int getMode() {
        return mode;
    }

    public long getTime() {
        return anchor.getTimeInMillis();
    }

    public int getMonth() {
        return anchor.get(Calendar.MONTH) + 1;
    }

    public int getYear() {
        return anchor.get(Calendar.YEAR);
    }

    //doi kieu thi quay ve hien tai
    public void setMode(int mode) {
        this.mode = mode;
        anchor.setTimeInMillis(System.currentTimeMillis());
    }

    //step = -1: ky truoc, 1: ky sau
    public void move(int step) {
        if (mode == DAY) {
            anchor.add(Calendar.DAY_OF_MONTH, step);
        } else if (mode == WEEK) {
            anchor.add(Calendar.DAY_OF_MONTH, 7 * step);
        } else {
            anchor.set(Calendar.DAY_OF_MONTH, 1);
            anchor.add(Calendar.MONTH, step);
        }
    }

    private Calendar start() {
        Calendar c = (Calendar) anchor.clone();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        if (mode == WEEK) {
            int back = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7;
            c.add(Calendar.DAY_OF_MONTH, -back);
        } else if (mode == MONTH) {
            c.set(Calendar.DAY_OF_MONTH, 1);
        }
        return c;
    }

    public long getFrom() {
        return start().getTimeInMillis();
    }

    public long getTo() {
        Calendar c = start();
        if (mode == DAY) {
            c.add(Calendar.DAY_OF_MONTH, 1);
        } else if (mode == WEEK) {
            c.add(Calendar.DAY_OF_MONTH, 7);
        } else {
            c.add(Calendar.MONTH, 1);
        }
        return c.getTimeInMillis() - 1;
    }

    //ky dang xem da la ky hien tai (hoac sau do)
    public boolean isLatest() {
        return getTo() >= System.currentTimeMillis();
    }

    public String getLabel() {
        if (mode == DAY) {
            return DateUtils.format(getFrom());
        } else if (mode == WEEK) {
            return DateUtils.formatShort(getFrom()) + " - " + DateUtils.formatShort(getTo());
        }
        return "Tháng " + getMonth() + "/" + getYear();
    }
}
