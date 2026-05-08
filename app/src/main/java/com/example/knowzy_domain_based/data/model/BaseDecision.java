package com.example.knowzy_domain_based.data.model;

import android.os.Parcel;
import android.os.Parcelable;

public class BaseDecision implements Parcelable {

    private String input;
    private String situation;
    private String meaning;
    private String risk;
    private double confidence;
    private long timestamp;

    public BaseDecision() {
        // Required for Firestore
    }

    public BaseDecision(String input, String situation, String meaning, String risk, double confidence, long timestamp) {
        this.input = input;
        this.situation = situation;
        this.meaning = meaning;
        this.risk = risk;
        this.confidence = confidence;
        this.timestamp = timestamp;
    }

    protected BaseDecision(Parcel in) {
        input = in.readString();
        situation = in.readString();
        meaning = in.readString();
        risk = in.readString();
        confidence = in.readDouble();
        timestamp = in.readLong();
    }

    public static final Creator<BaseDecision> CREATOR = new Creator<BaseDecision>() {
        @Override
        public BaseDecision createFromParcel(Parcel in) {
            return new BaseDecision(in);
        }

        @Override
        public BaseDecision[] newArray(int size) {
            return new BaseDecision[size];
        }
    };

    public String getInput() { return input; }
    public String getSituation() { return situation; }
    public String getMeaning() { return meaning; }
    public String getRisk() { return risk; }
    public double getConfidence() { return confidence; }
    public long getTimestamp() { return timestamp; }

    @Override
    public int describeContents() { return 0; }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(input);
        dest.writeString(situation);
        dest.writeString(meaning);
        dest.writeString(risk);
        dest.writeDouble(confidence);
        dest.writeLong(timestamp);
    }
}